package com.vickyshub.health.vital;

import java.util.List;

public record HealthVitalChartDto(
		String field,
		String label,
		List<HealthVitalChartPointDto> points) {
}
