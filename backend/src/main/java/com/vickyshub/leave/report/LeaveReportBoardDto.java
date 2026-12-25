package com.vickyshub.leave.report;

import com.vickyshub.leave.dashboard.LeaveBalancesDto;
import com.vickyshub.leave.dashboard.LeaveForecastPointDto;
import com.vickyshub.leave.holiday.HolidayDto;
import java.util.List;
import java.util.Map;

public record LeaveReportBoardDto(
		int year,
		LeaveBalancesDto balances,
		List<LeaveReportsDto.MonthUsage> monthly,
		List<Double> plannedByMonth,
		List<Double> actualByMonth,
		List<LeaveForecastPointDto> trend,
		List<LeaveForecastPointDto> forecast,
		Yearly yearly,
		List<UsageRow> usage,
		PlannedVsActual plannedVsActual,
		HolidaySummary holidays) {

	public record Yearly(int activePlans, int holidays, int monthsAccrued) {
	}

	public record UsageRow(String type, double used, double available, double pool, int percent) {
	}

	public record PlannedVsActual(
			double plannedWorking,
			double plannedCancelled,
			double actualDays,
			int matched,
			double variance) {
	}

	public record HolidaySummary(int count, Map<String, Integer> byType, List<HolidayDto> holidays) {
	}
}
