package com.vickyshub.health.vital;

public record HealthVitalSummaryDto(
		String field,
		String value,
		String unit,
		String date,
		String time,
		String status) {
}
