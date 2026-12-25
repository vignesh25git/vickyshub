package com.vickyshub.dto;

import java.math.BigDecimal;
import java.util.List;

public record GroceryDateTotalsResponse(
		List<String> dates,
		int shoppingDays,
		int purchaseCount,
		BigDecimal totalSpent,
		List<DateTotal> totals) {

	public record DateTotal(String date, BigDecimal total) {
	}
}
