package com.vickyshub.health.inventory;

import java.util.List;

public record HealthPlannerDto(
		String start,
		String end,
		int days,
		String hint,
		List<HealthPlannerRowDto> rows) {
}
