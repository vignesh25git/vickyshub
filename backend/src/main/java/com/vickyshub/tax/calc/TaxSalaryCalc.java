package com.vickyshub.tax.calc;

import java.util.ArrayList;
import java.util.List;

import com.vickyshub.tax.common.TaxTotalsDto;
import com.vickyshub.tax.earning.TaxMonthDto;
import com.vickyshub.tax.year.TaxYearDto;

final class TaxSalaryCalc {

	private TaxSalaryCalc() {
	}

	static TaxTotalsDto totals(TaxYearDto d) {
		double basic = 0, hra = 0, special = 0, conveyance = 0, medical = 0, payout = 0, arrears = 0;
		double food = 0, pf = 0, vpf = 0, pt = 0, it = 0, hraEx = 0, foodEx = 0;
		for (TaxMonthDto month : TaxNum.list(d.months())) {
			basic += TaxNum.num(month.basic());
			hra += TaxNum.num(month.hra());
			special += TaxNum.num(month.special());
			conveyance += TaxNum.num(month.conveyance());
			medical += TaxNum.num(month.medical());
			payout += TaxNum.num(month.payout());
			arrears += TaxNum.num(month.arrears());
			food += TaxNum.num(month.food());
			pf += TaxNum.num(month.pf());
			vpf += TaxNum.num(month.vpf());
			pt += TaxNum.num(month.pt());
			it += TaxNum.num(month.it());
			hraEx += TaxNum.num(month.hraEx());
			foodEx += TaxNum.num(month.foodEx());
		}
		double grossCore = basic + hra + special + conveyance + medical + payout + arrears;
		double gross = grossCore + (TaxNum.bool(d.foodAddToGross()) ? food : 0);
		return new TaxTotalsDto(basic, hra, special, conveyance, medical, payout, arrears, food, pf, vpf, pt, it, hraEx, foodEx, grossCore, gross);
	}

	static List<TaxMonthDto> withExemptions(TaxYearDto d, TaxYearCfg yearCfg) {
		double rent = TaxNum.num(TaxCalc.extra(d).rentPaid());
		List<TaxMonthDto> months = new ArrayList<>();
		for (TaxMonthDto month : TaxNum.list(d.months())) {
			months.add(new TaxMonthDto(
					month.basic(), month.hra(), month.special(), month.conveyance(), month.medical(),
					month.payout(), month.arrears(), month.food(), month.pf(), month.vpf(), month.pt(), month.it(),
					TaxNum.bd(hraMonth(month, rent, TaxNum.bool(d.metro()))),
					TaxNum.bd(Math.min(TaxNum.num(month.food()), yearCfg.foodCap))));
		}
		return months;
	}

	static double hraMonth(TaxMonthDto month, double rentAnnual, boolean metro) {
		double rent = rentAnnual / 12d;
		double hra = TaxNum.num(month.hra());
		double basic = TaxNum.num(month.basic());
		if (hra == 0 || rent == 0 || basic == 0) {
			return 0;
		}
		return Math.max(0, Math.min(hra, Math.min(Math.max(0, rent - 0.1 * basic), (metro ? 0.5 : 0.4) * basic)));
	}

	static boolean ptOn(TaxYearDto d) {
		return d.ptDeduct() == null || TaxNum.bool(d.ptDeduct());
	}
}
