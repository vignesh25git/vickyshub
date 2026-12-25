package com.vickyshub.personal.tax;

import java.math.BigDecimal;

public record TaxDto(
		String id,
		String title,
		String type,
		String account,
		Integer fyStart,
		String half,
		String period,
		BigDecimal amount,
		String paidOn,
		String nextDue,
		String notes,
		String familyId,
		Boolean current) {
}
