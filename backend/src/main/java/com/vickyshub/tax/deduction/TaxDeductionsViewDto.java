package com.vickyshub.tax.deduction;

import java.util.Map;

public record TaxDeductionsViewDto(
		Map<String, TaxDeductionDto> c80,
		Map<String, TaxDeductionDto> via,
		Map<String, TaxDeductionDto> ccd) {
}
