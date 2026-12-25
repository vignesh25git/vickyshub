package com.vickyshub.tax.board;

import java.util.List;

public record TaxTakeHomeDto(
		Integer monthIndex,
		String monthName,
		Boolean paid,
		String payDate,
		String title,
		List<TaxSlipRowDto> earnings,
		List<TaxSlipRowDto> deductions,
		Double earnTotal,
		Double dedTotal,
		Double net,
		Boolean plannedTds,
		Boolean ptOn) {
}
