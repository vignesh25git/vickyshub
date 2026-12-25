package com.vickyshub.health.vital;

public record HealthVitalChartPointDto(
		String date,
		String label,
		Double value,
		int height) {
}
