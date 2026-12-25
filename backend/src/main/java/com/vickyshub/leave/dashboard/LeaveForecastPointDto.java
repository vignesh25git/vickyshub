package com.vickyshub.leave.dashboard;


public record LeaveForecastPointDto(
		String label,
		int year,
		int month,
		double CL,
		double EL,
		double SL,
		double total,
		double earnedEL,
		double earnedSL) {
}
