package com.vickyshub.dto;

import java.math.BigDecimal;
import java.util.List;

public record GroceryDateDetailResponse(
		String date,
		List<ItemDay> items) {

	public record ItemDay(
			String name,
			String status,
			String qtyLabel,
			int purchaseCount,
			BigDecimal lastPrice,
			BigDecimal perUnit,
			String unit,
			List<String> units,
			String totalChange,
			String unitChange,
			List<GroceryPurchaseResponse> history) {
	}
}
