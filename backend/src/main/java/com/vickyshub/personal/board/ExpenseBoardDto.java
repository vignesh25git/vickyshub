package com.vickyshub.personal.board;

import java.math.BigDecimal;
import java.util.List;

import com.vickyshub.personal.dashboard.GraphCategoryDto;
import com.vickyshub.personal.expense.ExpenseDto;

public record ExpenseBoardDto(
		String month,
		List<ExpenseDto> rows,
		BigDecimal total,
		int count,
		String topCategory,
		BigDecimal topCategoryAmount,
		String topMode,
		BigDecimal topModeAmount,
		List<GraphCategoryDto> byMode,
		List<String> categories,
		List<String> subcategories,
		List<String> modes) {
}
