package com.vickyshub.health.vital;

public record HealthVitalStatDto(
		String label,
		int count,
		String latest,
		String min,
		String max,
		String avg,
		String unit) {
}
