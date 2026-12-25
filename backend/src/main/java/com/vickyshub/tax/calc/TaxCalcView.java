package com.vickyshub.tax.calc;

import java.util.ArrayList;
import java.util.List;

import com.vickyshub.tax.board.TaxCfgViewDto;
import com.vickyshub.tax.board.TaxSlabViewDto;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.rule.TaxSlabDto;
import com.vickyshub.tax.year.TaxYearDto;

public final class TaxCalcView {

	private TaxCalcView() {
	}

	public static TaxCfgViewDto cfg(TaxDocumentDto doc, String fy) {
		TaxYearCfg year = TaxYearCfg.cfg(doc, fy);
		return new TaxCfgViewDto(
				year.label, year.start, year.newSlabs, year.oldSlabs, year.stdNew, year.stdOld,
				year.rebateNew, year.rebateOld, year.foodCap, year.foodNew, year.stcgEq, year.ltcgEq,
				year.ltcgEx, year.ltcgOt, slabRows(year.newSlabs), slabRows(year.oldSlabs));
	}

	public static double propsPrincipal(TaxYearDto year) {
		return TaxHouseCalc.propsPrincipal(year);
	}

	public static double houseProperty(TaxYearDto year, String regime) {
		return TaxHouseCalc.houseProperty(year, regime);
	}

	public static boolean inCalc(com.vickyshub.tax.property.TaxPropertyDto prop) {
		return TaxHouseCalc.inCalc(prop);
	}

	public static double num(Object value) {
		return TaxNum.num(value);
	}

	private static List<TaxSlabViewDto> slabRows(List<TaxSlabDto> slabs) {
		List<TaxSlabViewDto> rows = new ArrayList<>();
		double prev = 0;
		for (int i = 0; i < slabs.size(); i++) {
			TaxSlabDto slab = slabs.get(i);
			double from = i == 0 ? 0 : prev + 1;
			Double upto = slab.upto();
			String range = upto == null ? "Above " + money(prev) : money(from) + " – " + money(upto);
			rows.add(new TaxSlabViewDto(range, from, upto, slab.rate(), Math.round(TaxNum.num(slab.rate()) * 1000) / 10d));
			if (upto != null) {
				prev = upto;
			}
		}
		return rows;
	}

	private static String money(double value) {
		return "₹" + Math.round(value);
	}
}
