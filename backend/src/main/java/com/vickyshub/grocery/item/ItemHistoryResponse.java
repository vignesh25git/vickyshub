package com.vickyshub.grocery.item;

import java.math.BigDecimal;
import java.util.List;

import com.vickyshub.grocery.purchase.PurchaseResponse;

public record ItemHistoryResponse(
		String name,
		BigDecimal lastPrice,
		BigDecimal lowest,
		BigDecimal highest,
		BigDecimal average,
		BigDecimal lowestPerUnit,
		BigDecimal highestPerUnit,
		String perUnitLabel,
		boolean perUnitComparable,
		int buyCount,
		BigDecimal changeAmount,
		String changeLabel,
		List<String> units,
		List<PurchaseResponse> purchases) {
}
