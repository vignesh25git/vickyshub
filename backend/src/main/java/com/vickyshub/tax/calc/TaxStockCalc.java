package com.vickyshub.tax.calc;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.vickyshub.tax.common.TaxCgDto;
import com.vickyshub.tax.common.TaxStockDto;
import com.vickyshub.tax.sale.TaxSaleDto;
import com.vickyshub.tax.year.TaxYearDto;

final class TaxStockCalc {

	private TaxStockCalc() {
	}

	static TaxStockDto stockTotals(TaxYearDto d) {
		double dividends = 0, eqSt = 0, eqLt = 0, otSt = 0, otLt = 0;
		for (var row : TaxNum.list(d.dividends())) {
			dividends += TaxNum.num(row.amount());
		}
		for (TaxSaleDto row : TaxNum.list(d.sales())) {
			double gain = TaxNum.num(row.sale()) - TaxNum.num(row.cost());
			String kind = row.kind() == null || row.kind().isBlank() ? "eq-st" : row.kind();
			if ("eq-lt".equals(kind)) {
				eqLt += gain;
			}
			else if ("ot-st".equals(kind)) {
				otSt += gain;
			}
			else if ("ot-lt".equals(kind)) {
				otLt += gain;
			}
			else {
				eqSt += gain;
			}
		}
		return new TaxStockDto(dividends, eqSt, eqLt, otSt, otLt);
	}

	static TaxStockDto zeroStock() {
		return new TaxStockDto(0d, 0d, 0d, 0d, 0d);
	}

	static TaxCgDto cgTax(TaxYearCfg year, TaxStockDto st) {
		Map<String, Double> g = new LinkedHashMap<>();
		g.put("eqSt", Math.max(0, st.eqSt()));
		g.put("otSt", Math.max(0, st.otSt()));
		g.put("eqLt", Math.max(0, st.eqLt()));
		g.put("otLt", Math.max(0, st.otLt()));
		setOff(Math.max(0, -st.eqSt()) + Math.max(0, -st.otSt()), g, List.of("otSt", "eqSt", "otLt", "eqLt"));
		setOff(Math.max(0, -st.eqLt()) + Math.max(0, -st.otLt()), g, List.of("otLt", "eqLt"));
		double eqLtTaxable = Math.max(0, g.get("eqLt") - year.ltcgEx);
		double eqSt = g.get("eqSt") * year.stcgEq;
		double eqLt = eqLtTaxable * year.ltcgEq;
		double otLt = g.get("otLt") * year.ltcgOt;
		return new TaxCgDto(eqSt, eqLt, otLt, eqSt + eqLt + otLt, g.get("otSt"), eqLtTaxable);
	}

	private static void setOff(double loss, Map<String, Double> gains, List<String> keys) {
		for (String key : keys) {
			double used = Math.min(loss, gains.get(key));
			gains.put(key, gains.get(key) - used);
			loss -= used;
		}
	}

	static TaxCalc.OtherTotals otherTotals(TaxYearDto d) {
		double total = 0;
		double sb = 0;
		for (var row : TaxNum.list(d.otherIncome())) {
			total += TaxNum.num(row.amount());
			if (TaxNum.bool(row.tta())) {
				sb += TaxNum.num(row.amount());
			}
		}
		return new TaxCalc.OtherTotals(total, sb);
	}
}
