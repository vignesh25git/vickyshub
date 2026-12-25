package com.vickyshub.leave.common;

import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.actual.ActualLeaveRequest;
import com.vickyshub.leave.actual.ActualLeaveService;
import com.vickyshub.leave.backup.LeaveBackupRequest;
import com.vickyshub.leave.backup.LeaveBackupService;
import com.vickyshub.leave.dashboard.LeaveBalancesDto;
import com.vickyshub.leave.dashboard.LeaveDashboardDto;
import com.vickyshub.leave.dashboard.LeaveDashboardService;
import com.vickyshub.leave.dashboard.LeaveValidationDto;
import com.vickyshub.leave.document.LeaveDocumentDto;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.holiday.HolidayImportRequest;
import com.vickyshub.leave.holiday.HolidayRequest;
import com.vickyshub.leave.holiday.HolidayService;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import com.vickyshub.leave.planned.PlannedLeaveRequest;
import com.vickyshub.leave.planned.PlannedLeaveService;
import com.vickyshub.leave.report.LeaveReportsDto;
import com.vickyshub.leave.setting.LeaveSettingService;
import com.vickyshub.leave.setting.SettingsDto;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LeaveService {

	private final LeaveStore store;
	private final LeaveDashboardService dashboard;
	private final PlannedLeaveService planned;
	private final ActualLeaveService actuals;
	private final HolidayService holidays;
	private final LeaveSettingService settings;
	private final LeaveBackupService backups;

	public LeaveService(
			LeaveStore store,
			LeaveDashboardService dashboard,
			PlannedLeaveService planned,
			ActualLeaveService actuals,
			HolidayService holidays,
			LeaveSettingService settings,
			LeaveBackupService backups) {
		this.store = store;
		this.dashboard = dashboard;
		this.planned = planned;
		this.actuals = actuals;
		this.holidays = holidays;
		this.settings = settings;
		this.backups = backups;
	}

	public LeaveDocumentDto document(String username) {
		return dashboard.document(username);
	}

	public LeaveDashboardDto dashboard(String username) {
		return dashboard.dashboard(username);
	}

	public LeaveBalancesDto balances(String username) {
		return dashboard.balances(username);
	}

	public List<PlannedLeaveDto> planned(String username) {
		return planned.list(username);
	}

	public List<ActualLeaveDto> actual(String username) {
		return actuals.list(username);
	}

	public List<HolidayDto> holidays(String username) {
		return holidays.list(username);
	}

	public SettingsDto settings(String username) {
		return settings.settings(username);
	}

	public LeaveReportsDto reports(String username, Integer year) {
		return dashboard.reports(username, year);
	}

	public LeaveValidationDto validatePlanned(String username, String id, PlannedLeaveRequest request) {
		return planned.validate(username, id, request);
	}

	public LeaveValidationDto validateActual(String username, String id, ActualLeaveRequest request) {
		return actuals.validate(username, id, request);
	}

	public PlannedLeaveDto createPlanned(String username, PlannedLeaveRequest request) {
		return planned.create(username, request);
	}

	public PlannedLeaveDto updatePlanned(String username, Long id, PlannedLeaveRequest request) {
		return planned.update(username, id, request);
	}

	public void deletePlanned(String username, Long id) {
		planned.delete(username, id);
	}

	public LeaveDocumentDto markTaken(String username, Long id) {
		return planned.markTaken(username, id);
	}

	public LeaveDocumentDto markNotTaken(String username, Long id) {
		return planned.markNotTaken(username, id);
	}

	public ActualLeaveDto createActual(String username, ActualLeaveRequest request) {
		return actuals.create(username, request);
	}

	public ActualLeaveDto updateActual(String username, Long id, ActualLeaveRequest request) {
		return actuals.update(username, id, request);
	}

	public void deleteActual(String username, Long id) {
		actuals.delete(username, id);
	}

	public HolidayDto createHoliday(String username, HolidayRequest request) {
		return holidays.create(username, request);
	}

	public HolidayDto updateHoliday(String username, Long id, HolidayRequest request) {
		return holidays.update(username, id, request);
	}

	public void deleteHoliday(String username, Long id) {
		holidays.delete(username, id);
	}

	public List<HolidayDto> importHolidays(String username, HolidayImportRequest request) {
		return holidays.importHolidays(username, request);
	}

	public SettingsDto saveSettings(String username, SettingsDto request) {
		return settings.save(username, request);
	}

	public void saveNote(String username, String date, String note) {
		settings.saveNote(username, date, note);
	}

	public LeaveDocumentDto replaceFromBackup(String username, LeaveBackupRequest request) {
		return backups.replace(username, request);
	}

	public LeaveDocumentDto reset(String username) {
		return backups.reset(username);
	}

	public boolean hasRows(Long userId) {
		return store.hasRows(userId);
	}
}
