package com.vickyshub.dto;

import java.math.BigDecimal;

public record GroceryDashboardResponse(
		int itemCount,
		int purchaseCount,
		BigDecimal totalSpent,
		boolean empty) {
}
