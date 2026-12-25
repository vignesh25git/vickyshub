package com.vickyshub.dto;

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
