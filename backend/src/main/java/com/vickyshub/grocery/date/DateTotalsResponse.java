package com.vickyshub.grocery.date;

import java.math.BigDecimal;
import java.util.List;

public record DateTotalsResponse(
		List<String> dates,
		int shoppingDays,
		int purchaseCount,
		BigDecimal totalSpent,
		List<DateTotal> totals) {

	public record DateTotal(String date, BigDecimal total) {
	}
}
