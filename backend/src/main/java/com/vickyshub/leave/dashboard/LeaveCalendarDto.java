package com.vickyshub.leave.dashboard;

import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import java.util.List;

public record LeaveCalendarDto(int year, List<Month> months) {

	public record Month(int month, String name, int startPad, int daysInMonth, List<Day> days) {
	}

	public record Day(
			String date,
			int day,
			boolean weekend,
			boolean holiday,
			String holidayName,
			HolidayDto holidayRecord,
			boolean planned,
			PlannedLeaveDto plannedRecord,
			boolean actual,
			ActualLeaveDto actualRecord,
			boolean bridge,
			boolean longWeekend,
			String notes) {
	}
}
