package com.vickyshub.personal.card;

public record CreditCardDto(
		String id,
		String name,
		Integer billingStartDay,
		Integer billingEndDay,
		Integer statementDay,
		Integer gracePeriodDays,
		String notes,
		CardCycleDto openCycle,
		Boolean cyclePaid) {
}
