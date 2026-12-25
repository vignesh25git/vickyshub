package com.vickyshub.tax.year;

import java.math.BigDecimal;

public record TaxExtraDto(
		BigDecimal rentPaid,
		BigDecimal eduLoan,
		BigDecimal donation,
		BigDecimal houseLoanPrev,
		BigDecimal profTax) {
}
