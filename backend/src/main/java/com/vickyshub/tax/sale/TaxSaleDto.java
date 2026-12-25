package com.vickyshub.tax.sale;

import java.math.BigDecimal;

public record TaxSaleDto(
		Long id,
		String lotId,
		String buyDate,
		String date,
		String name,
		BigDecimal qty,
		BigDecimal sale,
		BigDecimal cost,
		String kind) {
}
