package com.vickyshub.personal.rental;

import java.math.BigDecimal;

public record RentalDto(
		String id,
		String title,
		String tenant,
		String phone,
		BigDecimal rentAmount,
		BigDecimal amount,
		String rentTiming,
		Integer dueDay,
		String agreementStart,
		Integer agreementMonths,
		String agreementEnd,
		String status,
		String notes,
		String targetMonth) {
}
