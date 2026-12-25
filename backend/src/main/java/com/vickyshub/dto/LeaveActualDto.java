package com.vickyshub.dto;

public record LeaveActualDto(
		String id,
		String date,
		String type,
		boolean halfDay,
		String reason,
		String fromPlanId) {
}
