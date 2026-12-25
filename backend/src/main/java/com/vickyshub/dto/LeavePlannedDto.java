package com.vickyshub.dto;

public record LeavePlannedDto(
		String id,
		String startDate,
		String endDate,
		String type,
		String status,
		boolean halfDay,
		String reason,
		Double days) {
}
