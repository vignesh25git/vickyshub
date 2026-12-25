package com.vickyshub.personal.budget;

import java.math.BigDecimal;

public record BudgetDto(
		String id,
		String month,
		String category,
		BigDecimal planned) {
}
