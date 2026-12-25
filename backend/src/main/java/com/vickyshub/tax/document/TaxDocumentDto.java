package com.vickyshub.tax.document;

import java.util.List;
import java.util.Map;

import com.vickyshub.tax.holding.TaxHoldingDto;
import com.vickyshub.tax.rule.TaxFyRuleDto;
import com.vickyshub.tax.year.TaxYearDto;

public record TaxDocumentDto(
		String fy,
		Map<String, TaxYearDto> years,
		Map<String, TaxFyRuleDto> extraYears,
		List<TaxHoldingDto> holdings) {
}
