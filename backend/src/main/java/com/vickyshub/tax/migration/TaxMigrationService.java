package com.vickyshub.tax.migration;

import java.math.BigDecimal;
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
import com.vickyshub.repository.UserAccountRepository;
import com.vickyshub.tax.common.TaxService;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.holding.TaxHoldingDto;
import com.vickyshub.tax.property.TaxPropertyDto;
import com.vickyshub.tax.year.TaxYearDto;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class TaxMigrationService {

	private static final Logger log = LoggerFactory.getLogger(TaxMigrationService.class);

	private final UserAccountRepository users;
	private final TaxMigrationRunRepository runs;
	private final TaxMigrationStatusService status;
	private final TaxStateRepository states;
	private final TaxService tax;
	private final JdbcTemplate jdbc;
	private final ObjectMapper mapper;

	public TaxMigrationService(
			UserAccountRepository users,
			TaxMigrationRunRepository runs,
			TaxMigrationStatusService status,
			TaxStateRepository states,
			TaxService tax,
			JdbcTemplate jdbc,
			ObjectMapper mapper) {
		this.users = users;
		this.runs = runs;
		this.status = status;
		this.states = states;
		this.tax = tax;
		this.jdbc = jdbc;
		this.mapper = mapper;
	}

	public void migrateAll() {
		for (UserAccount user : users.findAll()) {
			try {
				migrateUser(user.getId());
			}
			catch (RuntimeException ex) {
				log.error("Tax migration stopped for user {}. Other users will still be tried.", user.getId(), ex);
			}
		}
	}

	public void migrateUser(Long userId) {
		TaxMigrationRun existing = runs.findByUserId(userId).orElse(null);
		if (existing != null && "SUCCESS".equals(existing.getStatus())) {
			return;
		}
		TaxMigrationRun run = null;
		List<TaxMigrationSkip> skipRows = new ArrayList<>();
		try {
			run = status.start(userId);
			Result result = migrateInTransaction(userId, run.isJsonImportDone(), skipRows);
			status.saveSkips(run.getId(), skipRows);
			status.finish(run.getId(), "SUCCESS", "Tax migration finished", result.counts(), result.jsonImported());
		}
		catch (RuntimeException ex) {
			log.error("Tax migration failed for user {}", userId, ex);
			if (run != null) {
				try {
					status.saveSkips(run.getId(), skipRows);
					status.finish(run.getId(), "FAILED", ex.getMessage(), null, false);
				}
				catch (RuntimeException saveEx) {
					log.error("Could not save tax migration failure for user {}. Full message: {}",
							userId, ex.getMessage(), saveEx);
				}
			}
		}
	}

	@Transactional
	public Result migrateInTransaction(Long userId, boolean jsonImportDone, List<TaxMigrationSkip> skipRows) {
		TableCounts before = tableCounts(userId);
		boolean imported = false;
		TableCounts expected = before;
		if (!jsonImportDone && before.recordTotal() == 0) {
			TaxDocumentDto json = readJson(userId, skipRows);
			if (json != null) {
				expected = jsonCounts(json);
				UserAccount user = users.findById(userId).orElseThrow();
				tax.replaceFromBackup(user.getUsername(), json);
				imported = true;
			}
		}
		TableCounts after = tableCounts(userId);
		if (!expected.sameRecords(after)) {
			throw new IllegalStateException(
					"Tax counts differ for user " + userId
							+ ": years " + expected.year + " vs " + after.year
							+ ", months " + expected.month + " vs " + after.month
							+ ", holdings " + expected.holding + " vs " + after.holding
							+ ", sales " + expected.sale + " vs " + after.sale
							+ ", properties " + expected.property + " vs " + after.property
							+ ", earn total " + expected.earnTotal + " vs " + after.earnTotal
							+ ", rent total " + expected.rentTotal + " vs " + after.rentTotal
							+ ", sale total " + expected.saleTotal + " vs " + after.saleTotal
							+ ", other total " + expected.otherTotal + " vs " + after.otherTotal);
		}
		return new Result(new TaxMigrationStatusService.Counts(
				before.year, after.year,
				before.month, after.month,
				before.holding, after.holding,
				before.sale, after.sale,
				before.property, after.property,
				before.earnTotal, after.earnTotal,
				before.rentTotal, after.rentTotal,
				before.saleTotal, after.saleTotal,
				before.otherTotal, after.otherTotal), imported);
	}

	private TaxDocumentDto readJson(Long userId, List<TaxMigrationSkip> skipRows) {
		return states.findById(userId).map(state -> {
			try {
				JsonNode root = mapper.readTree(state.getPayload());
				if (root == null || root.isEmpty()) {
					return null;
				}
				TaxDocumentDto parsed = mapper.treeToValue(root, TaxDocumentDto.class);
				return filter(parsed, skipRows);
			}
			catch (RuntimeException ex) {
				throw new IllegalStateException("Could not read tax_state for user " + userId, ex);
			}
		}).orElse(null);
	}

	private TaxDocumentDto filter(TaxDocumentDto raw, List<TaxMigrationSkip> skipRows) {
		Map<String, TaxYearDto> years = new LinkedHashMap<>();
		if (raw.years() != null) {
			raw.years().forEach((fy, year) -> {
				if (fy == null || fy.isBlank() || year == null) {
					skipRows.add(skip("year", fy == null ? "?" : fy, "Year is missing a financial year key", String.valueOf(year)));
					return;
				}
				years.put(fy, year);
			});
		}
		List<TaxHoldingDto> holdings = new ArrayList<>();
		if (raw.holdings() != null) {
			for (TaxHoldingDto item : raw.holdings()) {
				if (item == null || item.name() == null || item.name().isBlank()) {
					skipRows.add(skip("holding", item == null || item.id() == null ? "?" : item.id(), "Holding is missing a name", String.valueOf(item)));
					continue;
				}
				holdings.add(item);
			}
		}
		return new TaxDocumentDto(raw.fy(), years, raw.extraYears() == null ? Map.of() : raw.extraYears(), holdings);
	}

	private TaxMigrationSkip skip(String table, String sourceId, String reason, String raw) {
		TaxMigrationSkip row = new TaxMigrationSkip();
		row.setSourceTable(table);
		row.setSourceId(sourceId);
		row.setReason(reason);
		row.setRawData(raw == null ? "" : raw);
		return row;
	}

	private TableCounts tableCounts(Long userId) {
		return new TableCounts(
				count("select count(*) from tax.year where user_id = ?", userId),
				count("select count(*) from tax.month_earning where user_id = ?", userId),
				count("select count(*) from tax.holding where user_id = ?", userId),
				count("select count(*) from tax.sale where user_id = ?", userId),
				count("select count(*) from tax.property where user_id = ?", userId),
				sum("select coalesce(sum(basic+hra+special+conveyance+medical+payout+arrears+food), 0) from tax.month_earning where user_id = ?", userId),
				sum("select coalesce(sum(rent), 0) from tax.property where user_id = ?", userId),
				sum("select coalesce(sum(sale_amount), 0) from tax.sale where user_id = ?", userId),
				sum("select coalesce(sum(amount), 0) from tax.other_income where user_id = ?", userId));
	}

	private TableCounts jsonCounts(TaxDocumentDto json) {
		int years = json.years() == null ? 0 : json.years().size();
		int months = 0;
		int sales = 0;
		int properties = 0;
		BigDecimal earn = BigDecimal.ZERO;
		BigDecimal rent = BigDecimal.ZERO;
		BigDecimal sale = BigDecimal.ZERO;
		BigDecimal other = BigDecimal.ZERO;
		if (json.years() != null) {
			for (TaxYearDto year : json.years().values()) {
				if (year == null) {
					continue;
				}
				months += year.months() == null ? 0 : year.months().size();
				sales += year.sales() == null ? 0 : year.sales().size();
				properties += year.props() == null ? 0 : year.props().size();
				if (year.months() != null) {
					for (var month : year.months()) {
						earn = earn.add(nvl(month.basic())).add(nvl(month.hra())).add(nvl(month.special()))
								.add(nvl(month.conveyance())).add(nvl(month.medical())).add(nvl(month.payout()))
								.add(nvl(month.arrears())).add(nvl(month.food()));
					}
				}
				if (year.props() != null) {
					for (TaxPropertyDto prop : year.props()) {
						rent = rent.add(nvl(prop.rent()));
					}
				}
				if (year.sales() != null) {
					for (var row : year.sales()) {
						sale = sale.add(nvl(row.sale()));
					}
				}
				if (year.otherIncome() != null) {
					for (var row : year.otherIncome()) {
						other = other.add(nvl(row.amount()));
					}
				}
			}
		}
		int holdings = json.holdings() == null ? 0 : json.holdings().size();
		return new TableCounts(years, months, holdings, sales, properties, earn, rent, sale, other);
	}

	private BigDecimal nvl(BigDecimal value) {
		return value == null ? BigDecimal.ZERO : value;
	}

	private int count(String sql, Long userId) {
		Integer value = jdbc.queryForObject(sql, Integer.class, userId);
		return value == null ? 0 : value;
	}

	private BigDecimal sum(String sql, Long userId) {
		BigDecimal value = jdbc.queryForObject(sql, BigDecimal.class, userId);
		return value == null ? BigDecimal.ZERO : value;
	}

	private record TableCounts(
			int year, int month, int holding, int sale, int property,
			BigDecimal earnTotal, BigDecimal rentTotal, BigDecimal saleTotal, BigDecimal otherTotal) {
		int recordTotal() {
			return year + month + holding + sale + property;
		}

		boolean sameRecords(TableCounts other) {
			return year == other.year && month == other.month && holding == other.holding
					&& sale == other.sale && property == other.property
					&& earnTotal.compareTo(other.earnTotal) == 0
					&& rentTotal.compareTo(other.rentTotal) == 0
					&& saleTotal.compareTo(other.saleTotal) == 0
					&& otherTotal.compareTo(other.otherTotal) == 0;
		}
	}

	public record Result(TaxMigrationStatusService.Counts counts, boolean jsonImported) {
	}
}
