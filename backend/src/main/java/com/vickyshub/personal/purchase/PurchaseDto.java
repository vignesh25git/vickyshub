package com.vickyshub.personal.purchase;

import java.math.BigDecimal;

public record PurchaseDto(
		String id,
		String title,
		BigDecimal amount,
		String date,
		String vendor,
		BigDecimal warrantyYears,
		String warrantyUntil,
		String returnStatus,
		String returnDate,
		BigDecimal refundAmount,
		String refundDate,
		String notes) {
}
