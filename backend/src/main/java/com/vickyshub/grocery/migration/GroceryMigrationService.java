package com.vickyshub.grocery.migration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.entity.UserAccount;
import com.vickyshub.grocery.correction.CorrectionService;
import com.vickyshub.grocery.correction.ItemNameMatcher;
import com.vickyshub.grocery.correction.OkPair;
import com.vickyshub.grocery.correction.OkPairRepository;
import com.vickyshub.grocery.item.Item;
import com.vickyshub.grocery.item.ItemRepository;
import com.vickyshub.grocery.purchase.PurchaseRequest;
import com.vickyshub.grocery.purchase.PurchaseService;
import com.vickyshub.grocery.store.Store;
import com.vickyshub.grocery.store.StoreRepository;
import com.vickyshub.grocery.unit.UnitNormalizer;
import com.vickyshub.repository.UserAccountRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class GroceryMigrationService {

	private static final Logger log = LoggerFactory.getLogger(GroceryMigrationService.class);

	private final UserAccountRepository users;
	private final MigrationRunRepository runs;
	private final MigrationStatusService status;
	private final JdbcTemplate jdbc;
	private final UnitNormalizer units;
	private final ItemNameMatcher names;
	private final ItemRepository items;
	private final StoreRepository stores;
	private final OkPairRepository okPairs;
	private final CorrectionService corrections;
	private final PurchaseService purchases;
	private final GroceryStateRepository states;
	private final ObjectMapper mapper;
	private GroceryMigrationWork work;

	public GroceryMigrationService(
			UserAccountRepository users,
			MigrationRunRepository runs,
			MigrationStatusService status,
			JdbcTemplate jdbc,
			UnitNormalizer units,
			ItemNameMatcher names,
			ItemRepository items,
			StoreRepository stores,
			OkPairRepository okPairs,
			CorrectionService corrections,
			PurchaseService purchases,
			GroceryStateRepository states,
			ObjectMapper mapper) {
		this.users = users;
		this.runs = runs;
		this.status = status;
		this.jdbc = jdbc;
		this.units = units;
		this.names = names;
		this.items = items;
		this.stores = stores;
		this.okPairs = okPairs;
		this.corrections = corrections;
		this.purchases = purchases;
		this.states = states;
		this.mapper = mapper;
	}

	@org.springframework.beans.factory.annotation.Autowired
	public void setWork(@org.springframework.context.annotation.Lazy GroceryMigrationWork work) {
		this.work = work;
	}

	public void migrateAll() {
		for (UserAccount user : users.findAll()) {
			try {
				migrateUser(user.getId());
			}
			catch (RuntimeException ex) {
				log.error("Grocery migration stopped for user {}. Other users will still be tried.", user.getId(), ex);
			}
		}
	}

	public void migrateUser(Long userId) {
		MigrationRun existing = runs.findByUserId(userId).orElse(null);
		if (existing != null && "SUCCESS".equals(existing.getStatus())) {
			return;
		}
		MigrationRun run = null;
		List<MigrationSkip> skipRows = new ArrayList<>();
		try {
			run = status.start(userId);
			MigrationStatusService.Counts counts = work.run(userId, skipRows);
			status.saveSkips(run.getId(), skipRows);
			status.finish(run.getId(), "SUCCESS", "Grocery migration finished", counts, true);
		}
		catch (MigrationWaitException ex) {
			log.warn("Grocery migration waiting for user {}: {}", userId, ex.getMessage());
			saveOutcome(run, skipRows, "WAITING_FOR_INPUT", ex.getMessage());
		}
		catch (RuntimeException ex) {
			log.error("Grocery migration failed for user {}", userId, ex);
			saveOutcome(run, skipRows, "FAILED", ex.getMessage());
		}
	}

	private void saveOutcome(MigrationRun run, List<MigrationSkip> skipRows, String outcome, String message) {
		if (run == null) {
			return;
		}
		try {
			status.saveSkips(run.getId(), skipRows);
			status.finish(run.getId(), outcome, message, null, false);
		}
		catch (RuntimeException ex) {
			log.error("Could not save grocery migration status {} for run {}. Full message: {}",
					outcome, run.getId(), message, ex);
		}
	}

	public MigrationStatusService.Counts migrateUserInTransaction(Long userId, List<MigrationSkip> skipRows) {
		reportNameClashes(userId);
		JsonSnapshot json = readJson(userId, skipRows);
		boolean jsonImportDone = runs.findByUserId(userId).map(MigrationRun::isJsonImportDone).orElse(false);
		long purchaseCount = count("select count(*) from grocery.purchase where user_id = ?", userId);
		boolean willImportJson = !jsonImportDone && purchaseCount == 0 && json != null;

		if (willImportJson) {
			checkJsonUnits(json);
		}
		else {
			checkTableUnits(userId);
		}

		int purchaseBefore;
		int itemBefore;
		BigDecimal totalBefore;
		if (willImportJson) {
			purchaseBefore = json.purchaseCount();
			itemBefore = json.itemCount();
			totalBefore = json.total();
			importJson(userId, json);
		}
		else {
			purchaseBefore = (int) purchaseCount;
			itemBefore = count("select count(*) from grocery.item where user_id = ?", userId).intValue();
			totalBefore = total("select coalesce(sum(price), 0) from grocery.purchase where user_id = ?", userId);
			copyUnitCodes(userId);
			copyCorrectionPairs(userId, skipRows);
		}

		int purchaseAfter = count("select count(*) from grocery.purchase where user_id = ?", userId).intValue();
		int itemAfter = count("select count(*) from grocery.item where user_id = ?", userId).intValue();
		BigDecimal totalAfter = total("select coalesce(sum(price), 0) from grocery.purchase where user_id = ?", userId);
		if (purchaseBefore != purchaseAfter || itemBefore != itemAfter || totalBefore.compareTo(totalAfter) != 0) {
			throw new IllegalStateException(
					"Grocery counts or totals differ for user " + userId
							+ ": purchases " + purchaseBefore + " vs " + purchaseAfter
							+ ", items " + itemBefore + " vs " + itemAfter
							+ ", total " + totalBefore + " vs " + totalAfter);
		}
		return new MigrationStatusService.Counts(
				purchaseBefore, purchaseAfter, itemBefore, itemAfter, totalBefore, totalAfter);
	}

	private void reportNameClashes(Long userId) {
		List<String> itemClashes = clashNames("grocery.item", userId);
		List<String> storeClashes = clashNames("grocery.store", userId);
		if (!itemClashes.isEmpty() || !storeClashes.isEmpty()) {
			throw new MigrationWaitException(
					"Names differ only by case or spaces. Items: " + itemClashes + ". Stores: " + storeClashes);
		}
	}

	private List<String> clashNames(String table, Long userId) {
		List<String> namesFound = jdbc.query(
				"select name from " + table + " where user_id = ?",
				(rs, row) -> rs.getString("name"),
				userId);
		Map<String, List<String>> groups = new LinkedHashMap<>();
		for (String name : namesFound) {
			groups.computeIfAbsent(names.caseSpaceKey(name), key -> new ArrayList<>()).add(name);
		}
		return groups.values().stream()
				.filter(group -> group.stream().distinct().count() > 1)
				.map(group -> String.join(" | ", group))
				.toList();
	}

	private void checkTableUnits(Long userId) {
		List<String> unknown = new ArrayList<>();
		jdbc.query("select id, unit from grocery.purchase where user_id = ?", rs -> {
			String unit = rs.getString("unit");
			if (!units.isKnown(unit)) {
				unknown.add("purchase " + rs.getLong("id") + "=" + unit);
			}
		}, userId);
		jdbc.query("select id, default_unit from grocery.item where user_id = ?", rs -> {
			String unit = rs.getString("default_unit");
			if (!units.isKnown(unit)) {
				unknown.add("item " + rs.getLong("id") + "=" + unit);
			}
		}, userId);
		if (!unknown.isEmpty()) {
			throw new MigrationWaitException("Unknown units: " + unknown);
		}
	}

	private void checkJsonUnits(JsonSnapshot json) {
		List<String> unknown = json.rows().stream()
				.filter(row -> !units.isKnown(row.unit()))
				.map(row -> row.item() + "=" + row.unit())
				.toList();
		if (!unknown.isEmpty()) {
			throw new MigrationWaitException("Unknown units in grocery_state: " + unknown);
		}
	}

	private void copyUnitCodes(Long userId) {
		jdbc.query("select id, unit from grocery.purchase where user_id = ?", rs -> {
			String code = units.requireKnown(rs.getString("unit"));
			jdbc.update("update grocery.purchase set unit_code = ?, unit = ? where id = ? and user_id = ?",
					code, code, rs.getLong("id"), userId);
		}, userId);
		jdbc.query("select id, default_unit from grocery.item where user_id = ?", rs -> {
			String code = units.requireKnown(rs.getString("default_unit"));
			jdbc.update("update grocery.item set default_unit_code = ?, default_unit = ? where id = ? and user_id = ?",
					code, code, rs.getLong("id"), userId);
		}, userId);
	}

	private void copyCorrectionPairs(Long userId, List<MigrationSkip> skipRows) {
		for (OkPair pair : okPairs.findByUserId(userId)) {
			Item left = items.findByUserIdAndNameIgnoreCase(userId, pair.getLeftName()).orElse(null);
			Item right = items.findByUserIdAndNameIgnoreCase(userId, pair.getRightName()).orElse(null);
			if (left == null || right == null) {
				skipRows.add(skip("grocery.ok_pair", String.valueOf(pair.getId()),
						"Pair names match no item", pair.getLeftName() + "||" + pair.getRightName()));
				log.warn("Skipped grocery ok_pair {} for user {}: names match no item", pair.getId(), userId);
				continue;
			}
			corrections.savePair(userId, left, right);
		}
	}

	private void importJson(Long userId, JsonSnapshot json) {
		for (JsonRow row : json.rows()) {
			purchases.saveForUser(userId, new PurchaseRequest(
					row.item(), row.price(), row.qty(), units.requireKnown(row.unit()), row.date(), row.store()));
		}
		for (String pair : json.okPairs()) {
			String[] parts = pair.split("\\|\\|");
			if (parts.length == 2) {
				Item left = items.findByUserIdAndNameIgnoreCase(userId, parts[0]).orElse(null);
				Item right = items.findByUserIdAndNameIgnoreCase(userId, parts[1]).orElse(null);
				if (left != null && right != null) {
					corrections.savePair(userId, left, right);
				}
			}
		}
		copyUnitCodes(userId);
	}

	private JsonSnapshot readJson(Long userId, List<MigrationSkip> skipRows) {
		return states.findById(userId).map(state -> {
			try {
				JsonNode root = mapper.readTree(state.getPayload());
				JsonNode list = root.isArray() ? root : root.path("purchases");
				List<JsonRow> rows = new ArrayList<>();
				if (list.isArray()) {
					int index = 0;
					for (JsonNode node : list) {
						index++;
						if (!node.hasNonNull("item") || !node.hasNonNull("date") || !node.hasNonNull("price")) {
							skipRows.add(skip("vickyshub.grocery_state", String.valueOf(index),
									"JSON purchase is missing item, date, or price", node.toString()));
							continue;
						}
						String unit = node.path("unit").isMissingNode() || node.path("unit").isNull()
								? ""
								: node.path("unit").asText();
						rows.add(new JsonRow(
								node.path("item").asText(),
								node.path("price").decimalValue(),
								node.path("qty").isMissingNode() ? BigDecimal.ONE : node.path("qty").decimalValue(),
								unit,
								LocalDate.parse(node.path("date").asText().substring(0, 10)),
								node.path("store").asText("")));
					}
				}
				List<String> pairs = new ArrayList<>();
				JsonNode ok = root.path("okPairs");
				if (ok.isArray()) {
					ok.forEach(pair -> pairs.add(pair.asText()));
				}
				int itemCount = (int) rows.stream().map(row -> names.caseSpaceKey(row.item())).distinct().count();
				BigDecimal total = rows.stream().map(JsonRow::price).reduce(BigDecimal.ZERO, BigDecimal::add);
				return new JsonSnapshot(rows, pairs, rows.size(), itemCount, total);
			}
			catch (RuntimeException ex) {
				throw new IllegalStateException("Could not read grocery_state for user " + userId, ex);
			}
		}).orElse(null);
	}

	private MigrationSkip skip(String table, String sourceId, String reason, String raw) {
		MigrationSkip row = new MigrationSkip();
		row.setSourceTable(table);
		row.setSourceId(sourceId);
		row.setReason(reason);
		row.setRawData(raw);
		return row;
	}

	private Long count(String sql, Long userId) {
		Long value = jdbc.queryForObject(sql, Long.class, userId);
		return value == null ? 0L : value;
	}

	private BigDecimal total(String sql, Long userId) {
		BigDecimal value = jdbc.queryForObject(sql, BigDecimal.class, userId);
		return value == null ? BigDecimal.ZERO : value;
	}

	private record JsonRow(String item, BigDecimal price, BigDecimal qty, String unit, LocalDate date, String store) {
	}

	private record JsonSnapshot(List<JsonRow> rows, List<String> okPairs, int purchaseCount, int itemCount, BigDecimal total) {
	}
}
