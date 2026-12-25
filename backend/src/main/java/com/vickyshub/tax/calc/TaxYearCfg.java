package com.vickyshub.tax.calc;

import java.util.ArrayList;
import java.util.List;

import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.rule.TaxFyRuleDto;
import com.vickyshub.tax.rule.TaxRebateDto;
import com.vickyshub.tax.rule.TaxSlabDto;
import com.vickyshub.tax.year.TaxYearDto;

final class TaxYearCfg {

	double stdNew;
	double stdOld;
	TaxRebateDto rebateNew;
	TaxRebateDto rebateOld;
	double foodCap;
	boolean foodNew;
	double stcgEq;
	double ltcgEq;
	double ltcgEx;
	double ltcgOt;
	List<TaxSlabDto> newSlabs;
	List<TaxSlabDto> oldSlabs;
	String label;
	int start;

	static TaxYearCfg cfg(TaxDocumentDto doc, String fy) {
		TaxYearCfg listed = defaults(fy);
		TaxFyRuleDto extra = doc.extraYears() == null ? null : doc.extraYears().get(fy);
		if (extra != null) {
			listed.apply(extra);
		}
		TaxYearDto d = TaxCalc.year(doc, fy);
		if (d.newSlabs() != null) {
			listed.newSlabs = d.newSlabs();
		}
		if (d.oldSlabs() != null) {
			listed.oldSlabs = d.oldSlabs();
		}
		if (d.stdNew() != null) {
			listed.stdNew = TaxNum.num(d.stdNew());
		}
		if (d.stdOld() != null) {
			listed.stdOld = TaxNum.num(d.stdOld());
		}
		if (d.foodCap() != null) {
			listed.foodCap = TaxNum.num(d.foodCap());
		}
		if (d.foodNew() != null) {
			listed.foodNew = d.foodNew();
		}
		return listed;
	}

	static TaxYearCfg defaults(String fy) {
		int start = 2026;
		try {
			start = Integer.parseInt(fy.substring(0, 4));
		}
		catch (Exception ignored) {
		}
		TaxYearCfg year = new TaxYearCfg();
		year.start = start;
		year.label = "FY " + fy;
		year.stdNew = 75000;
		year.stdOld = 50000;
		year.rebateNew = start <= 2024 ? new TaxRebateDto(700000d, 25000d) : new TaxRebateDto(1200000d, 60000d);
		year.rebateOld = new TaxRebateDto(500000d, 12500d);
		year.foodCap = start >= 2026 ? 8800 : 2200;
		year.foodNew = start >= 2026;
		year.stcgEq = start >= 2025 ? 0.20 : 0.15;
		year.ltcgEq = start >= 2025 ? 0.125 : 0.10;
		year.ltcgEx = start >= 2025 ? 125000 : 100000;
		year.ltcgOt = 0.125;
		year.newSlabs = start <= 2024 ? newSlabsA() : newSlabsB();
		year.oldSlabs = oldSlabs();
		return year;
	}

	void apply(TaxFyRuleDto extra) {
		if (extra.label() != null && !extra.label().isBlank()) {
			label = extra.label();
		}
		if (extra.start() != null) {
			start = extra.start();
		}
		if (extra.stdNew() != null) {
			stdNew = TaxNum.num(extra.stdNew());
		}
		if (extra.stdOld() != null) {
			stdOld = TaxNum.num(extra.stdOld());
		}
		if (extra.rebateNew() != null) {
			rebateNew = extra.rebateNew();
		}
		if (extra.rebateOld() != null) {
			rebateOld = extra.rebateOld();
		}
		if (extra.foodCap() != null) {
			foodCap = TaxNum.num(extra.foodCap());
		}
		if (extra.foodNew() != null) {
			foodNew = extra.foodNew();
		}
		if (extra.stcgEq() != null) {
			stcgEq = TaxNum.num(extra.stcgEq());
		}
		if (extra.ltcgEq() != null) {
			ltcgEq = TaxNum.num(extra.ltcgEq());
		}
		if (extra.ltcgEx() != null) {
			ltcgEx = TaxNum.num(extra.ltcgEx());
		}
		if (extra.ltcgOt() != null) {
			ltcgOt = TaxNum.num(extra.ltcgOt());
		}
		if (extra.newSlabs() != null) {
			newSlabs = extra.newSlabs();
		}
		if (extra.oldSlabs() != null) {
			oldSlabs = extra.oldSlabs();
		}
	}

	private static List<TaxSlabDto> newSlabsA() {
		return slabs(new double[][] { { 300000, 0 }, { 700000, 0.05 }, { 1000000, 0.10 }, { 1200000, 0.15 }, { 1500000, 0.20 }, { Double.POSITIVE_INFINITY, 0.30 } });
	}

	private static List<TaxSlabDto> newSlabsB() {
		return slabs(new double[][] { { 400000, 0 }, { 800000, 0.05 }, { 1200000, 0.10 }, { 1600000, 0.15 }, { 2000000, 0.20 }, { 2400000, 0.25 }, { Double.POSITIVE_INFINITY, 0.30 } });
	}

	private static List<TaxSlabDto> oldSlabs() {
		return slabs(new double[][] { { 250000, 0 }, { 500000, 0.05 }, { 1000000, 0.20 }, { Double.POSITIVE_INFINITY, 0.30 } });
	}

	private static List<TaxSlabDto> slabs(double[][] rows) {
		List<TaxSlabDto> out = new ArrayList<>();
		for (double[] row : rows) {
			out.add(new TaxSlabDto(Double.isInfinite(row[0]) ? null : row[0], row[1]));
		}
		return out;
	}
}
