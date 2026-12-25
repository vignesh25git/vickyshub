package com.vickyshub.tax.calc;

import com.vickyshub.tax.dashboard.TaxTdsDto;
import com.vickyshub.tax.year.TaxYearDto;

public final class TaxPackCalcAccess {

	private TaxPackCalcAccess() {
	}

	public static TaxTdsDto tds(TaxYearDto year, double tax, boolean includeAdvance) {
		return TaxPackCalc.tdsPlan(year, tax, includeAdvance);
	}
}
