package com.vickyshub.leave.report;

import com.vickyshub.leave.dashboard.LeaveBalancesDto;
import com.vickyshub.leave.dashboard.LeaveForecastPointDto;
import java.util.List;

public record LeaveReportsDto(
		int year,
		LeaveBalancesDto balances,
		List<MonthUsage> monthly,
		List<LeaveForecastPointDto> trend,
		List<LeaveForecastPointDto> forecast) {

	public record MonthUsage(int month, double CL, double EL, double SL) {
	}
}
