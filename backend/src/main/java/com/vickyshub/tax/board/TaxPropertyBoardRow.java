package com.vickyshub.tax.board;

import com.vickyshub.tax.property.TaxPropertyDto;

public record TaxPropertyBoardRow(
		TaxPropertyDto property,
		Boolean loanOn,
		Boolean inCalc,
		Double netOld,
		Double netNew,
		String kindLabel,
		String detail) {
}
