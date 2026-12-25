package com.vickyshub.leave.migration;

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
import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.backup.LeaveBackupRequest;
import com.vickyshub.leave.common.LeaveService;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import com.vickyshub.repository.UserAccountRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class LeaveMigrationService {

	private static final Logger log = LoggerFactory.getLogger(LeaveMigrationService.class);

	private final UserAccountRepository users;
	private final LeaveMigrationRunRepository runs;
	private final LeaveMigrationStatusService status;
	private final LeaveStateRepository states;
	private final LeaveService leave;
	private final JdbcTemplate jdbc;
	private final ObjectMapper mapper;

	public LeaveMigrationService(
			UserAccountRepository users,
			LeaveMigrationRunRepository runs,
			LeaveMigrationStatusService status,
			LeaveStateRepository states,
			LeaveService leave,
			JdbcTemplate jdbc,
			ObjectMapper mapper) {
		this.users = users;
		this.runs = runs;
		this.status = status;
		this.states = states;
		this.leave = leave;
		this.jdbc = jdbc;
		this.mapper = mapper;
	}

	public void migrateAll() {
		for (UserAccount user : users.findAll()) {
			try {
				migrateUser(user.getId());
			}
			catch (RuntimeException ex) {
				log.error("Leave migration stopped for user {}. Other users will still be tried.", user.getId(), ex);
			}
		}
	}

	public void migrateUser(Long userId) {
		LeaveMigrationRun existing = runs.findByUserId(userId).orElse(null);
		if (existing != null && "SUCCESS".equals(existing.getStatus())) {
			return;
		}
		LeaveMigrationRun run = null;
		List<LeaveMigrationSkip> skipRows = new ArrayList<>();
		try {
			run = status.start(userId);
			Result result = migrateInTransaction(userId, run.isJsonImportDone(), skipRows);
			status.saveSkips(run.getId(), skipRows);
			status.finish(run.getId(), "SUCCESS", "Leave migration finished", result.counts(), result.jsonImported());
		}
		catch (RuntimeException ex) {
			log.error("Leave migration failed for user {}", userId, ex);
			if (run != null) {
				try {
					status.saveSkips(run.getId(), skipRows);
					status.finish(run.getId(), "FAILED", ex.getMessage(), null, false);
				}
				catch (RuntimeException saveEx) {
					log.error("Could not save leave migration failure for user {}. Full message: {}",
							userId, ex.getMessage(), saveEx);
				}
			}
		}
	}

	@Transactional
	public Result migrateInTransaction(Long userId, boolean jsonImportDone, List<LeaveMigrationSkip> skipRows) {
		TableCounts before = tableCounts(userId);
		boolean imported = false;
		TableCounts expected = before;
		if (!jsonImportDone && before.total() == 0) {
			LeaveBackupRequest json = readJson(userId, skipRows);
			if (json != null) {
				expected = jsonCounts(json);
				UserAccount user = users.findById(userId).orElseThrow();
				leave.replaceFromBackup(user.getUsername(), json);
				imported = true;
			}
		}
		TableCounts after = tableCounts(userId);
		if (expected.holiday != after.holiday || expected.planned != after.planned
				|| expected.actual != after.actual || expected.note != after.note
				|| Double.compare(expected.actualDays, after.actualDays) != 0) {
			throw new IllegalStateException(
					"Leave counts differ for user " + userId
							+ ": holidays " + expected.holiday + " vs " + after.holiday
							+ ", planned " + expected.planned + " vs " + after.planned
							+ ", actual " + expected.actual + " vs " + after.actual
							+ ", notes " + expected.note + " vs " + after.note
							+ ", actual days " + expected.actualDays + " vs " + after.actualDays);
		}
		return new Result(new LeaveMigrationStatusService.Counts(
				before.holiday, after.holiday,
				before.planned, after.planned,
				before.actual, after.actual,
				before.note, after.note), imported);
	}

	private LeaveBackupRequest readJson(Long userId, List<LeaveMigrationSkip> skipRows) {
		return states.findById(userId).map(state -> {
			try {
				JsonNode root = mapper.readTree(state.getPayload());
				if (root == null || root.isEmpty()) {
					return null;
				}
				LeaveBackupRequest raw = mapper.treeToValue(root, LeaveBackupRequest.class);
				return filterJson(raw, skipRows);
			}
			catch (RuntimeException ex) {
				throw new IllegalStateException("Could not read leave_state for user " + userId, ex);
			}
		}).orElse(null);
	}

	private LeaveBackupRequest filterJson(LeaveBackupRequest raw, List<LeaveMigrationSkip> skipRows) {
		List<HolidayDto> holidays = new ArrayList<>();
		if (raw.holidays() != null) {
			for (HolidayDto item : raw.holidays()) {
				if (item == null || item.date() == null || item.date().isBlank() || item.name() == null || item.name().isBlank()) {
					skipRows.add(skip("holiday", item == null || item.id() == null ? "?" : item.id(),
							"Holiday is missing a name or date", String.valueOf(item)));
					continue;
				}
				holidays.add(item);
			}
		}
		List<PlannedLeaveDto> planned = new ArrayList<>();
		if (raw.plannedLeaves() != null) {
			for (PlannedLeaveDto item : raw.plannedLeaves()) {
				if (item == null || item.startDate() == null || item.endDate() == null || item.type() == null) {
					skipRows.add(skip("planned_leave", item == null || item.id() == null ? "?" : item.id(),
							"Planned leave is missing dates or type", String.valueOf(item)));
					continue;
				}
				planned.add(item);
			}
		}
		List<ActualLeaveDto> actual = new ArrayList<>();
		if (raw.actualLeaves() != null) {
			for (ActualLeaveDto item : raw.actualLeaves()) {
				if (item == null || item.date() == null || item.type() == null) {
					skipRows.add(skip("actual_leave", item == null || item.id() == null ? "?" : item.id(),
							"Actual leave is missing a date or type", String.valueOf(item)));
					continue;
				}
				actual.add(item);
			}
		}
		Map<String, String> notes = new LinkedHashMap<>();
		if (raw.dayNotes() != null) {
			raw.dayNotes().forEach((date, note) -> {
				if (date == null || date.isBlank() || note == null || note.isBlank()) {
					skipRows.add(skip("day_note", date == null ? "?" : date, "Day note is empty", String.valueOf(note)));
					return;
				}
				notes.put(date, note);
			});
		}
		return new LeaveBackupRequest(raw.settings(), holidays, planned, actual, notes);
	}

	private LeaveMigrationSkip skip(String table, String sourceId, String reason, String raw) {
		LeaveMigrationSkip row = new LeaveMigrationSkip();
		row.setSourceTable(table);
		row.setSourceId(sourceId);
		row.setReason(reason);
		row.setRawData(raw == null ? "" : raw);
		return row;
	}

	private TableCounts tableCounts(Long userId) {
		return new TableCounts(
				count("select count(*) from `leave`.holiday where user_id = ?", userId),
				count("select count(*) from `leave`.planned_leave where user_id = ?", userId),
				count("select count(*) from `leave`.actual_leave where user_id = ?", userId),
				count("select count(*) from `leave`.day_note where user_id = ?", userId),
				days("select coalesce(sum(case when half_day then 0.5 else 1 end), 0) from `leave`.actual_leave where user_id = ?", userId));
	}

	private TableCounts jsonCounts(LeaveBackupRequest json) {
		double actualDays = 0;
		if (json.actualLeaves() != null) {
			for (ActualLeaveDto item : json.actualLeaves()) {
				actualDays += item.halfDay() ? 0.5 : 1;
			}
		}
		return new TableCounts(
				json.holidays() == null ? 0 : json.holidays().size(),
				json.plannedLeaves() == null ? 0 : json.plannedLeaves().size(),
				json.actualLeaves() == null ? 0 : json.actualLeaves().size(),
				json.dayNotes() == null ? 0 : json.dayNotes().size(),
				actualDays);
	}

	private int count(String sql, Long userId) {
		Integer value = jdbc.queryForObject(sql, Integer.class, userId);
		return value == null ? 0 : value;
	}

	private double days(String sql, Long userId) {
		Double value = jdbc.queryForObject(sql, Double.class, userId);
		return value == null ? 0 : value;
	}

	private record TableCounts(int holiday, int planned, int actual, int note, double actualDays) {
		int total() {
			return holiday + planned + actual + note;
		}
	}

	public record Result(LeaveMigrationStatusService.Counts counts, boolean jsonImported) {
	}
}
