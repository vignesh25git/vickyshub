package com.vickyshub.personal.subscription;

import java.math.BigDecimal;

public record SubscriptionDto(
		String id,
		String name,
		BigDecimal amount,
		String cycle,
		String startDate,
		String lastPaid,
		String nextDue,
		String category,
		String status,
		String notes,
		String familyId) {
}
