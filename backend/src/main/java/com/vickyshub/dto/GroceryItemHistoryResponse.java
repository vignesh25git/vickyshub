package com.vickyshub.dto;

import java.math.BigDecimal;
import java.util.List;

public record GroceryItemHistoryResponse(
		String name,
		BigDecimal lastPrice,
		BigDecimal lowest,
		BigDecimal highest,
		BigDecimal average,
		int buyCount,
		BigDecimal changeAmount,
		String changeLabel,
		List<String> units,
		List<GroceryPurchaseResponse> purchases) {
}
