package com.vickyshub.health.migration;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.entity.UserAccount;
import com.vickyshub.health.backup.HealthBackupRequest;
import com.vickyshub.health.common.HealthService;
import com.vickyshub.health.document.HealthKeysDto;
import com.vickyshub.health.inventory.InventoryDto;
import com.vickyshub.health.medicine.MedicineDto;
import com.vickyshub.health.schedule.ScheduleDto;
import com.vickyshub.health.visit.VisitDto;
import com.vickyshub.health.vital.VitalDto;
import com.vickyshub.repository.UserAccountRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class HealthMigrationService {

	private static final Logger log = LoggerFactory.getLogger(HealthMigrationService.class);

	private final UserAccountRepository users;
	private final HealthMigrationRunRepository runs;
	private final HealthMigrationStatusService status;
	private final HealthStateRepository states;
	private final HealthService health;
	private final JdbcTemplate jdbc;
	private final ObjectMapper mapper;

	public HealthMigrationService(
			UserAccountRepository users,
			HealthMigrationRunRepository runs,
			HealthMigrationStatusService status,
			HealthStateRepository states,
			HealthService health,
			JdbcTemplate jdbc,
			ObjectMapper mapper) {
		this.users = users;
		this.runs = runs;
		this.status = status;
		this.states = states;
		this.health = health;
		this.jdbc = jdbc;
		this.mapper = mapper;
	}

	public void migrateAll() {
		for (UserAccount user : users.findAll()) {
			try {
				migrateUser(user.getId());
			}
			catch (RuntimeException ex) {
				log.error("Health migration stopped for user {}. Other users will still be tried.", user.getId(), ex);
			}
		}
	}

	public void migrateUser(Long userId) {
		HealthMigrationRun existing = runs.findByUserId(userId).orElse(null);
		if (existing != null && "SUCCESS".equals(existing.getStatus())) {
			return;
		}
		HealthMigrationRun run = null;
		List<HealthMigrationSkip> skipRows = new ArrayList<>();
		try {
			run = status.start(userId);
			Result result = migrateInTransaction(userId, run.isJsonImportDone(), skipRows);
			status.saveSkips(run.getId(), skipRows);
			status.finish(run.getId(), "SUCCESS", "Health migration finished", result.counts(), result.jsonImported());
		}
		catch (RuntimeException ex) {
			log.error("Health migration failed for user {}", userId, ex);
			if (run != null) {
				try {
					status.saveSkips(run.getId(), skipRows);
					status.finish(run.getId(), "FAILED", ex.getMessage(), null, false);
				}
				catch (RuntimeException saveEx) {
					log.error("Could not save health migration failure for user {}. Full message: {}",
							userId, ex.getMessage(), saveEx);
				}
			}
		}
	}

	@Transactional
	public Result migrateInTransaction(Long userId, boolean jsonImportDone, List<HealthMigrationSkip> skipRows) {
		TableCounts before = tableCounts(userId);
		boolean imported = false;
		TableCounts expected = before;
		if (!jsonImportDone && before.total() == 0) {
			HealthBackupRequest json = readJson(userId, skipRows);
			if (json != null) {
				expected = jsonCounts(json);
				UserAccount user = users.findById(userId).orElseThrow();
				health.replaceAll(user.getUsername(), json);
				imported = true;
			}
		}
		TableCounts after = tableCounts(userId);
		if (expected.visit != after.visit || expected.medicine != after.medicine || expected.schedule != after.schedule
				|| expected.inventory != after.inventory || expected.vital != after.vital
				|| expected.qty.compareTo(after.qty) != 0) {
			throw new IllegalStateException(
					"Health counts differ for user " + userId
							+ ": visits " + expected.visit + " vs " + after.visit
							+ ", medicines " + expected.medicine + " vs " + after.medicine
							+ ", schedule " + expected.schedule + " vs " + after.schedule
							+ ", inventory " + expected.inventory + " vs " + after.inventory
							+ ", vitals " + expected.vital + " vs " + after.vital
							+ ", qty " + expected.qty + " vs " + after.qty);
		}
		return new Result(new HealthMigrationStatusService.Counts(
				before.visit, after.visit,
				before.medicine, after.medicine,
				before.schedule, after.schedule,
				before.inventory, after.inventory,
				before.vital, after.vital,
				before.qty, after.qty), imported);
	}

	private HealthBackupRequest readJson(Long userId, List<HealthMigrationSkip> skipRows) {
		return states.findById(userId).map(state -> {
			try {
				JsonNode root = mapper.readTree(state.getPayload());
				if (root == null || root.isEmpty()) {
					return null;
				}
				JsonNode keys = root.has("keys") ? root.get("keys") : root;
				HealthKeysDto parsed = mapper.treeToValue(keys, HealthKeysDto.class);
				return new HealthBackupRequest(filter(parsed, skipRows));
			}
			catch (RuntimeException ex) {
				throw new IllegalStateException("Could not read health_state for user " + userId, ex);
			}
		}).orElse(null);
	}

	private HealthKeysDto filter(HealthKeysDto raw, List<HealthMigrationSkip> skipRows) {
		List<VisitDto> visits = new ArrayList<>();
		if (raw.visits() != null) {
			for (VisitDto item : raw.visits()) {
				if (item == null || item.date() == null || item.date().isBlank()) {
					skipRows.add(skip("visit", item == null || item.id() == null ? "?" : item.id(), "Visit is missing a date", String.valueOf(item)));
					continue;
				}
				visits.add(item);
			}
		}
		List<MedicineDto> medicines = new ArrayList<>();
		if (raw.medicines() != null) {
			for (MedicineDto item : raw.medicines()) {
				if (item == null || item.name() == null || item.name().isBlank()) {
					skipRows.add(skip("medicine", item == null || item.id() == null ? "?" : item.id(), "Medicine is missing a name", String.valueOf(item)));
					continue;
				}
				medicines.add(item);
			}
		}
		List<InventoryDto> inventory = new ArrayList<>();
		if (raw.inventory() != null) {
			for (InventoryDto item : raw.inventory()) {
				if (item == null || item.med() == null || item.med().isBlank()) {
					skipRows.add(skip("inventory", item == null || item.id() == null ? "?" : item.id(), "Inventory row is missing a medicine name", String.valueOf(item)));
					continue;
				}
				inventory.add(item);
			}
		}
		List<VitalDto> vitals = new ArrayList<>();
		if (raw.vitals() != null) {
			for (VitalDto item : raw.vitals()) {
				if (item == null || item.date() == null || item.date().isBlank()) {
					skipRows.add(skip("vital", item == null || item.id() == null ? "?" : item.id(), "Vital is missing a date", String.valueOf(item)));
					continue;
				}
				vitals.add(item);
			}
		}
		List<ScheduleDto> schedule = new ArrayList<>();
		if (raw.schedule() != null) {
			for (ScheduleDto item : raw.schedule()) {
				if (item == null || item.date() == null || item.medId() == null || item.slot() == null) {
					skipRows.add(skip("schedule_log", item == null || item.medId() == null ? "?" : item.medId(), "Schedule row is missing date, medicine, or slot", String.valueOf(item)));
					continue;
				}
				schedule.add(item);
			}
		}
		return new HealthKeysDto(visits, medicines, schedule, inventory, vitals);
	}

	private HealthMigrationSkip skip(String table, String sourceId, String reason, String raw) {
		HealthMigrationSkip row = new HealthMigrationSkip();
		row.setSourceTable(table);
		row.setSourceId(sourceId);
		row.setReason(reason);
		row.setRawData(raw == null ? "" : raw);
		return row;
	}

	private TableCounts tableCounts(Long userId) {
		return new TableCounts(
				count("select count(*) from health.visit where user_id = ?", userId),
				count("select count(*) from health.medicine where user_id = ?", userId),
				count("select count(*) from health.schedule_log where user_id = ?", userId),
				count("select count(*) from health.inventory where user_id = ?", userId),
				count("select count(*) from health.vital where user_id = ?", userId),
				qty(userId));
	}

	private TableCounts jsonCounts(HealthBackupRequest json) {
		HealthKeysDto keys = json.keys();
		BigDecimal qty = BigDecimal.ZERO;
		if (keys.inventory() != null) {
			for (InventoryDto item : keys.inventory()) {
				qty = qty.add(item.qty() == null ? BigDecimal.ZERO : item.qty());
			}
		}
		return new TableCounts(
				size(keys.visits()),
				size(keys.medicines()),
				size(keys.schedule()),
				size(keys.inventory()),
				size(keys.vitals()),
				qty);
	}

	private int size(List<?> list) {
		return list == null ? 0 : list.size();
	}

	private int count(String sql, Long userId) {
		Integer value = jdbc.queryForObject(sql, Integer.class, userId);
		return value == null ? 0 : value;
	}

	private BigDecimal qty(Long userId) {
		BigDecimal value = jdbc.queryForObject("select coalesce(sum(qty), 0) from health.inventory where user_id = ?", BigDecimal.class, userId);
		return value == null ? BigDecimal.ZERO : value;
	}

	private record TableCounts(int visit, int medicine, int schedule, int inventory, int vital, BigDecimal qty) {
		int total() {
			return visit + medicine + schedule + inventory + vital;
		}
	}

	public record Result(HealthMigrationStatusService.Counts counts, boolean jsonImported) {
	}
}
