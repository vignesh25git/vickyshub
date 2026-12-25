package com.vickyshub.tax.common;

import java.util.List;

import com.vickyshub.tax.dashboard.TaxTdsDto;
import com.vickyshub.tax.earning.TaxMonthDto;

public record TaxComputeDto(
		String fy,
		TaxTotalsDto t,
		TaxPackDto used,
		TaxPackDto office,
		TaxPackDto neu,
		TaxPackDto old,
		TaxPackDto officeNew,
		TaxPackDto officeOld,
		Double c80raw,
		Double hp,
		TaxDeclaredDto declared,
		TaxTdsDto tds,
		List<TaxMonthDto> months) {
}
