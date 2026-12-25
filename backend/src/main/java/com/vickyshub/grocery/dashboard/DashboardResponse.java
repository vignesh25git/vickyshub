package com.vickyshub.grocery.dashboard;

import java.math.BigDecimal;

public record DashboardResponse(
		int itemCount,
		int purchaseCount,
		BigDecimal totalSpent,
		boolean empty) {
}
