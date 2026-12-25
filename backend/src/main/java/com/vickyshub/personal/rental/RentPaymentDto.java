package com.vickyshub.personal.rental;

import java.math.BigDecimal;

public record RentPaymentDto(
		String id,
		String rentalId,
		String month,
		BigDecimal amount,
		String paidOn) {
}
