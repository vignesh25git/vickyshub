package com.vickyshub.tax.year;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.vickyshub.tax.advance.TaxAdvanceDto;
import com.vickyshub.tax.deduction.TaxDeductionDto;
import com.vickyshub.tax.definition.TaxDefinitionDto;
import com.vickyshub.tax.dividend.TaxDividendDto;
import com.vickyshub.tax.earning.TaxMonthDto;
import com.vickyshub.tax.income.TaxOtherIncomeDto;
import com.vickyshub.tax.property.TaxPropertyDto;
import com.vickyshub.tax.rule.TaxSlabDto;
import com.vickyshub.tax.sale.TaxSaleDto;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TaxYearDto(
		String regime,
		String employer,
		Boolean metro,
		Boolean foodAddToGross,
		Boolean ptDeduct,
		Integer actualTill,
		Integer takeHomeMonth,
		Boolean propsSeeded,
		TaxExtraDto extra,
		Map<String, Boolean> earnCols,
		List<TaxMonthDto> months,
		Map<String, TaxDefinitionDto> def,
		Map<String, TaxDeductionDto> c80,
		Map<String, TaxDeductionDto> via,
		Map<String, TaxDeductionDto> ccd,
		List<TaxPropertyDto> props,
		List<TaxSaleDto> sales,
		List<TaxDividendDto> dividends,
		List<TaxAdvanceDto> advance,
		List<TaxOtherIncomeDto> otherIncome,
		List<TaxSlabDto> newSlabs,
		List<TaxSlabDto> oldSlabs,
		BigDecimal stdNew,
		BigDecimal stdOld,
		BigDecimal foodCap,
		Boolean foodNew) {
}
