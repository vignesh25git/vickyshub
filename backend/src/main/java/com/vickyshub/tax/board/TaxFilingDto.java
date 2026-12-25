package com.vickyshub.tax.board;

public record TaxFilingDto(
		Double remainOffice,
		Double remainItr,
		Double extra,
		Double tds,
		Double advance) {
}
