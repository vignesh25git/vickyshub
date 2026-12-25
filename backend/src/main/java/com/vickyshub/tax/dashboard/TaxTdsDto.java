package com.vickyshub.tax.dashboard;

public record TaxTdsDto(
		Integer last,
		String lastName,
		String next,
		Integer leftMonths,
		Double recoveredTds,
		Double adv,
		Double recovered,
		Double remain,
		Double planned) {
}
