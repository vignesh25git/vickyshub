package com.vickyshub.tax.calc;

import com.vickyshub.tax.property.TaxPropertyDto;
import com.vickyshub.tax.year.TaxYearDto;

public final class TaxHouseCalc {

	private TaxHouseCalc() {
	}

	public static boolean loanOn(TaxPropertyDto prop) {
		if (prop.hasLoan() != null && !TaxNum.bool(prop.hasLoan())) {
			return false;
		}
		return TaxNum.bool(prop.hasLoan()) || TaxNum.num(prop.interest()) > 0 || TaxNum.num(prop.principal()) > 0;
	}

	static boolean inCalc(TaxPropertyDto prop) {
		return prop.inCalc() == null || TaxNum.bool(prop.inCalc());
	}

	static double houseProperty(TaxYearDto d, String regime) {
		double letNet = 0;
		double selfInterest = 0;
		for (TaxPropertyDto prop : TaxNum.list(d.props())) {
			if (!inCalc(prop)) {
				continue;
			}
			double interest = loanOn(prop) ? TaxNum.num(prop.interest()) : 0;
			if ("self".equals(prop.type())) {
				selfInterest += interest;
				continue;
			}
			double nav = Math.max(0, TaxNum.num(prop.rent()) - TaxNum.num(prop.muni()));
			letNet += nav - nav * 0.3 - interest;
		}
		if ("new".equals(regime)) {
			return letNet > 0 ? letNet : 0;
		}
		double net = letNet - Math.min(selfInterest, 200000);
		if (net >= 0) {
			return net;
		}
		return Math.max(net, -200000);
	}

	public static double propNet(TaxPropertyDto prop, String regime) {
		double interest = loanOn(prop) ? TaxNum.num(prop.interest()) : 0;
		if ("self".equals(prop.type())) {
			return "new".equals(regime) ? 0 : -interest;
		}
		double nav = Math.max(0, TaxNum.num(prop.rent()) - TaxNum.num(prop.muni()));
		return nav - nav * 0.3 - interest;
	}

	static double propsPrincipal(TaxYearDto d) {
		double total = 0;
		for (TaxPropertyDto prop : TaxNum.list(d.props())) {
			if (inCalc(prop) && loanOn(prop)) {
				total += TaxNum.num(prop.principal());
			}
		}
		return total;
	}
}
