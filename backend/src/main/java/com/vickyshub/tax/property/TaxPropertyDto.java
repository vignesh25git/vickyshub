package com.vickyshub.tax.property;

import java.math.BigDecimal;

public record TaxPropertyDto(
		Long id,
		String name,
		String type,
		BigDecimal rent,
		BigDecimal muni,
		Boolean hasLoan,
		BigDecimal interest,
		BigDecimal principal,
		Boolean inCalc) {
}
