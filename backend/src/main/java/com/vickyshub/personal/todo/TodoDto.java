package com.vickyshub.personal.todo;

import java.math.BigDecimal;

public record TodoDto(
		String id,
		String title,
		String kind,
		String dueDate,
		BigDecimal amount,
		String notes,
		Boolean done) {
}
