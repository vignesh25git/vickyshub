package com.vickyshub.leave.dashboard;

import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.planned.PlannedLeaveDto;

public record LeaveDayDto(
		String date,
		boolean weekend,
		boolean holiday,
		String holidayName,
		HolidayDto holidayRecord,
		ActualLeaveDto actual,
		PlannedLeaveDto planned,
		String notes,
		String meta,
		boolean canRemove) {
}
