package com.vickyshub.personal.subscription;

import java.math.BigDecimal;

public record SubscriptionRenewalDto(
		String id,
		String familyId,
		String subId,
		BigDecimal amount,
		String cycle,
		String startDate,
		String lastPaid,
		String nextDue,
		String loggedOn) {
}
