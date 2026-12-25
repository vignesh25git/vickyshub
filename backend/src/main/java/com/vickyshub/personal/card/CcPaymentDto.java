package com.vickyshub.personal.card;

public record CcPaymentDto(
		String id,
		String cardId,
		String periodKey,
		String paidOn,
		Boolean noDue) {
}
