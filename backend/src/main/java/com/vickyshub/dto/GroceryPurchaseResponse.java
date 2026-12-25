package com.vickyshub.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GroceryPurchaseResponse(
		Long id,
		String item,
		BigDecimal price,
		BigDecimal qty,
		String unit,
		LocalDate date,
		String store,
		BigDecimal perUnit) {
}
