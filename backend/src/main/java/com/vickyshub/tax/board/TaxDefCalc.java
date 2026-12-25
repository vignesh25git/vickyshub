package com.vickyshub.tax.board;

import java.util.List;
import java.util.Map;

import com.vickyshub.tax.calc.TaxCalcView;
import com.vickyshub.tax.definition.TaxDefinitionDto;
import com.vickyshub.tax.year.TaxYearDto;

final class TaxDefCalc {

	private static final List<String> SALARY = List.of("basic", "hra", "special", "conveyance", "medical", "payout", "arrears", "food");

	private TaxDefCalc() {
	}

	static TaxDefPackageDto pack(TaxYearDto year) {
		Map<String, TaxDefinitionDto> def = year.def() == null ? Map.of() : year.def();
		double salaryA = 0, salaryM = 0;
		for (String key : SALARY) {
			salaryA += annual(def, key);
			salaryM += monthly(def, key);
		}
		double foodA = annual(def, "food");
		double foodM = monthly(def, "food");
		double inc = annual(def, "incentive");
		double pfA = annual(def, "pf");
		double pfM = monthly(def, "pf");
		double vpfA = annual(def, "vpf");
		double vpfM = monthly(def, "vpf");
		boolean foodOn = Boolean.TRUE.equals(year.foodAddToGross());
		double cashA = salaryA - foodA;
		double cashM = salaryM - foodM;
		double taxGrossM = foodOn ? salaryM : cashM;
		double taxGrossA = foodOn ? salaryA : cashA;
		double grossCompM = cashM + pfM + vpfM;
		double grossCompA = cashA + pfA + vpfA;
		double ctc = grossCompA + inc;
		String hint = foodOn ? "Includes food (not PF, not incentive)" : "No food in tax gross; PF and incentive not included";
		return new TaxDefPackageDto(taxGrossM, taxGrossA, pfM + vpfM, pfA + vpfA, grossCompM, grossCompA, ctc, inc, hint);
	}

	private static double monthly(Map<String, TaxDefinitionDto> def, String key) {
		TaxDefinitionDto row = def.get(key);
		return row == null ? 0 : TaxCalcView.num(row.monthly());
	}

	private static double annual(Map<String, TaxDefinitionDto> def, String key) {
		TaxDefinitionDto row = def.get(key);
		return row == null ? 0 : TaxCalcView.num(row.annual());
	}
}
