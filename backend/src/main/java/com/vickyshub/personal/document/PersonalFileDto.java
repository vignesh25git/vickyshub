package com.vickyshub.personal.document;

import java.math.BigDecimal;

public record PersonalFileDto(
		String id,
		String type,
		String name,
		String number,
		String provider,
		BigDecimal amount,
		String issueDate,
		String expiryDate,
		String notes) {
}
