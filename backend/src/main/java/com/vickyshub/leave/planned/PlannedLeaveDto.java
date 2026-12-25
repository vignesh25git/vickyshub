package com.vickyshub.leave.planned;


public record PlannedLeaveDto(
		String id,
		String startDate,
		String endDate,
		String type,
		String status,
		boolean halfDay,
		String reason,
		Double days) {
}
