package com.vickyshub.grocery.purchase;

import java.math.BigDecimal;
import java.util.List;

public record PurchaseListResponse(
		List<PurchaseResponse> purchases,
		List<String> dates,
		int purchaseCount,
		int itemCount,
		BigDecimal totalSpent,
		boolean empty) {
}
