package com.vickyshub.personal.card;

public record CardCycleDto(
		String periodKey,
		String statementDate,
		String dueDate,
		String billingStart,
		String billingEnd) {
}
