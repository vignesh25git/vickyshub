package com.vickyshub.tax.holding;

import java.math.BigDecimal;

public record TaxHoldingDto(
		String id,
		String type,
		String name,
		String date,
		BigDecimal qty,
		BigDecimal price,
		BigDecimal charges,
		BigDecimal fmv) {
}
