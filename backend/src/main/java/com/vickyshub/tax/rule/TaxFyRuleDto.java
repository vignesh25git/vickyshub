package com.vickyshub.tax.rule;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TaxFyRuleDto(
		String label,
		Integer start,
		BigDecimal stdNew,
		BigDecimal stdOld,
		TaxRebateDto rebateNew,
		TaxRebateDto rebateOld,
		BigDecimal foodCap,
		Boolean foodNew,
		BigDecimal stcgEq,
		BigDecimal ltcgEq,
		BigDecimal ltcgEx,
		BigDecimal ltcgOt,
		List<TaxSlabDto> newSlabs,
		List<TaxSlabDto> oldSlabs) {
}
