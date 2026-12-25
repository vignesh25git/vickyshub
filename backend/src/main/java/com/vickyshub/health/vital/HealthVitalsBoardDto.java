package com.vickyshub.health.vital;

import java.util.List;

public record HealthVitalsBoardDto(
		List<HealthVitalSummaryDto> summary,
		List<HealthVitalChartDto> charts,
		List<HealthVitalRowDto> readings,
		List<HealthVitalStatDto> stats) {
}
