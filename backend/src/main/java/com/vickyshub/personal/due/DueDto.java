package com.vickyshub.personal.due;

import java.math.BigDecimal;

public record DueDto(
		String id,
		String title,
		String person,
		BigDecimal amount,
		String direction,
		String dueDate,
		String status,
		String paidOn,
		String notes) {
}
