package com.vickyshub.personal.budget;

import java.math.BigDecimal;

public record BudgetRowDto(
		String category,
		BigDecimal planned,
		BigDecimal actual,
		BigDecimal variance,
		int usedPct,
		boolean over) {
}
