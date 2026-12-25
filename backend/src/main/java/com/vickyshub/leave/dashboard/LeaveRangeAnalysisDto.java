package com.vickyshub.leave.dashboard;

import java.util.List;

public record LeaveRangeAnalysisDto(
		double total,
		int calendarDays,
		double working,
		int weekendOverlap,
		int holidayOverlap,
		List<String> workingDates,
		List<String> allDates,
		List<String> holidayNames,
		double chargeable) {
}
