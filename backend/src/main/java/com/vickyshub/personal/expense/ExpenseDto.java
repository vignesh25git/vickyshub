package com.vickyshub.personal.expense;

import java.math.BigDecimal;

public record ExpenseDto(
		String id,
		String title,
		BigDecimal amount,
		String date,
		String category,
		String subcategory,
		String paymentMode,
		String notes,
		String sourceId) {
}
