package com.vickyshub.health.inventory;

import java.math.BigDecimal;

public record HealthPlannerRowDto(
		String name,
		String strength,
		String unit,
		BigDecimal dailyDose,
		Integer daysDue,
		BigDecimal needed,
		BigDecimal inStockNow,
		BigDecimal atStart,
		BigDecimal before,
		BigDecimal toBuy,
		String frequency,
		boolean occasional) {
}
