package com.vickyshub.tax.dashboard;

public record TaxDashboardDto(
		String fy,
		Double newTax,
		Double oldTax,
		String cheaper,
		TaxTdsDto tds,
		Boolean empty) {
}
