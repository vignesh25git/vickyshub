package com.vickyshub.grocery.date;

import java.math.BigDecimal;
import java.util.List;

import com.vickyshub.grocery.purchase.PurchaseResponse;

public record DateDetailResponse(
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
			List<PurchaseResponse> history) {
	}
}
