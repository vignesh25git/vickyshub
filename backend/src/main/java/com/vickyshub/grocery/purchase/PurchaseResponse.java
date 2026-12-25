package com.vickyshub.grocery.purchase;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PurchaseResponse(
		Long id,
		String item,
		BigDecimal price,
		BigDecimal qty,
		String unit,
		LocalDate date,
		String store,
		BigDecimal perUnit,
		BigDecimal comparablePerUnit,
		String comparableUnit) {
}
