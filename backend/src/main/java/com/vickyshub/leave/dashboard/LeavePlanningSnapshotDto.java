package com.vickyshub.leave.dashboard;


public record LeavePlanningSnapshotDto(
		String from,
		int planCount,
		double plannedDays,
		double plannedEL,
		double plannedCL,
		double plannedSL,
		double elCarryRemaining,
		double elCarryAfterPlans,
		double currentYearEL,
		double elAvailable,
		double elAvailableAfterPlans) {
}
