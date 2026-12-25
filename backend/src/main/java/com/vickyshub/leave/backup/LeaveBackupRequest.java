package com.vickyshub.leave.backup;

import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import com.vickyshub.leave.setting.SettingsDto;
import java.util.List;
import java.util.Map;

public record LeaveBackupRequest(
		SettingsDto settings,
		List<HolidayDto> holidays,
		List<PlannedLeaveDto> plannedLeaves,
		List<ActualLeaveDto> actualLeaves,
		Map<String, String> dayNotes) {
}
