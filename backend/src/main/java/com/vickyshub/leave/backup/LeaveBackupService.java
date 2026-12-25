package com.vickyshub.leave.backup;

import com.vickyshub.leave.actual.ActualLeave;
import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.actual.ActualLeaveRepository;
import com.vickyshub.leave.common.LeaveStore;
import com.vickyshub.leave.document.LeaveDocumentDto;
import com.vickyshub.leave.holiday.Holiday;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.holiday.HolidayRepository;
import com.vickyshub.leave.note.DayNote;
import com.vickyshub.leave.note.DayNoteRepository;
import com.vickyshub.leave.planned.PlannedLeave;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import com.vickyshub.leave.planned.PlannedLeaveRepository;
import com.vickyshub.leave.setting.Setting;
import com.vickyshub.leave.setting.SettingRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaveBackupService {

	private final LeaveStore store;
	private final SettingRepository settings;
	private final HolidayRepository holidays;
	private final PlannedLeaveRepository planned;
	private final ActualLeaveRepository actuals;
	private final DayNoteRepository notes;

	public LeaveBackupService(
			LeaveStore store,
			SettingRepository settings,
			HolidayRepository holidays,
			PlannedLeaveRepository planned,
			ActualLeaveRepository actuals,
			DayNoteRepository notes) {
		this.store = store;
		this.settings = settings;
		this.holidays = holidays;
		this.planned = planned;
		this.actuals = actuals;
		this.notes = notes;
	}

	@Transactional
	public LeaveDocumentDto replace(String username, LeaveBackupRequest request) {
		Long userId = store.userId(username);
		store.clearUser(userId);
		Setting setting = store.defaults(userId);
		if (request.settings() != null) {
			store.applySettings(setting, request.settings());
		}
		settings.save(setting);
		Map<String, Long> planIds = new LinkedHashMap<>();
		saveHolidays(userId, request);
		savePlans(userId, request, planIds);
		saveActuals(userId, request, planIds);
		saveNotes(userId, request);
		return store.document(userId);
	}

	@Transactional
	public LeaveDocumentDto reset(String username) {
		Long userId = store.userId(username);
		store.clearUser(userId);
		settings.save(store.defaults(userId));
		return store.document(userId);
	}

	private void saveHolidays(Long userId, LeaveBackupRequest request) {
		if (request.holidays() == null) {
			return;
		}
		for (HolidayDto item : request.holidays()) {
			if (item.date() == null || item.name() == null) {
				continue;
			}
			Holiday row = new Holiday();
			row.setUserId(userId);
			row.setName(item.name().trim());
			row.setHolidayDate(LocalDate.parse(item.date().substring(0, 10)));
			row.setType(item.type() == null || item.type().isBlank() ? "Festival" : item.type());
			holidays.save(row);
		}
	}

	private void savePlans(Long userId, LeaveBackupRequest request, Map<String, Long> planIds) {
		if (request.plannedLeaves() == null) {
			return;
		}
		for (PlannedLeaveDto item : request.plannedLeaves()) {
			PlannedLeave row = new PlannedLeave();
			row.setUserId(userId);
			row.setStartDate(LocalDate.parse(item.startDate().substring(0, 10)));
			row.setEndDate(LocalDate.parse(item.endDate().substring(0, 10)));
			row.setType(item.type());
			row.setStatus(item.status() == null ? "Planned" : item.status());
			row.setHalfDay(item.halfDay());
			row.setReason(item.reason() == null ? "" : item.reason());
			planned.save(row);
			if (item.id() != null) {
				planIds.put(item.id(), row.getId());
			}
		}
	}

	private void saveActuals(Long userId, LeaveBackupRequest request, Map<String, Long> planIds) {
		if (request.actualLeaves() == null) {
			return;
		}
		for (ActualLeaveDto item : request.actualLeaves()) {
			ActualLeave row = new ActualLeave();
			row.setUserId(userId);
			row.setLeaveDate(LocalDate.parse(item.date().substring(0, 10)));
			row.setType(item.type());
			row.setHalfDay(item.halfDay());
			row.setReason(item.reason() == null ? "" : item.reason());
			if (item.fromPlanId() != null && planIds.containsKey(item.fromPlanId())) {
				row.setFromPlanId(planIds.get(item.fromPlanId()));
			}
			actuals.save(row);
		}
	}

	private void saveNotes(Long userId, LeaveBackupRequest request) {
		if (request.dayNotes() == null) {
			return;
		}
		request.dayNotes().forEach((date, note) -> {
			if (date == null || note == null || note.isBlank()) {
				return;
			}
			DayNote row = new DayNote();
			row.setUserId(userId);
			row.setNoteDate(LocalDate.parse(date.substring(0, 10)));
			row.setNote(note.trim());
			notes.save(row);
		});
	}
}
