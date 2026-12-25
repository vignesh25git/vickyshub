package com.vickyshub.leave.dashboard;

import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import java.util.List;

public record LeaveOverviewDto(
		String today,
		String todayStatus,
		LeaveBalancesDto balances,
		LeavePlanningSnapshotDto planning,
		LeaveTakenDto taken,
		WeekSummary thisWeek,
		WeekSummary nextWeek,
		MonthSummary month,
		HolidayCountdown countdown,
		List<UpcomingPlan> upcomingPlanned,
		List<UpcomingHoliday> upcomingHolidays,
		boolean empty) {

	public record WeekSummary(String start, String end, List<WeekPlan> plans, List<HolidayDto> holidays) {
	}

	public record WeekPlan(PlannedLeaveDto plan, double days) {
	}

	public record MonthSummary(
			String monthName,
			double used,
			double CL,
			double EL,
			double SL,
			int plannedStarting,
			int holidays,
			boolean empty) {
	}

	public record HolidayCountdown(HolidayDto holiday, int daysUntil) {
	}

	public record UpcomingPlan(PlannedLeaveDto plan, double working) {
	}

	public record UpcomingHoliday(HolidayDto holiday, int daysUntil) {
	}
}
