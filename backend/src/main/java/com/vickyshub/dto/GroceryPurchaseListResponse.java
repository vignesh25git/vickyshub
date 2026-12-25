package com.vickyshub.dto;

import java.math.BigDecimal;
import java.util.List;

public record GroceryPurchaseListResponse(
		List<GroceryPurchaseResponse> purchases,
		List<String> dates,
		int purchaseCount,
		int itemCount,
		BigDecimal totalSpent,
		boolean empty) {
}
