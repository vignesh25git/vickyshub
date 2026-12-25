package com.vickyshub.tax.board;

import java.util.List;

import com.vickyshub.tax.rule.TaxRebateDto;
import com.vickyshub.tax.rule.TaxSlabDto;

public record TaxCfgViewDto(
		String label,
		Integer start,
		List<TaxSlabDto> newSlabs,
		List<TaxSlabDto> oldSlabs,
		Double stdNew,
		Double stdOld,
		TaxRebateDto rebateNew,
		TaxRebateDto rebateOld,
		Double foodCap,
		Boolean foodNew,
		Double stcgEq,
		Double ltcgEq,
		Double ltcgEx,
		Double ltcgOt,
		List<TaxSlabViewDto> newSlabRows,
		List<TaxSlabViewDto> oldSlabRows) {
}
