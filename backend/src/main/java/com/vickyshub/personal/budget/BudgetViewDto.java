package com.vickyshub.personal.budget;

import java.math.BigDecimal;
import java.util.List;

public record BudgetViewDto(
		String month,
		BigDecimal plannedTotal,
		BigDecimal actualTotal,
		int overCount,
		boolean over,
		List<BudgetRowDto> rows) {
}
