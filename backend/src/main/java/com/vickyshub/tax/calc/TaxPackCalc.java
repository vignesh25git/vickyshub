package com.vickyshub.tax.calc;

import java.util.ArrayList;
import java.util.List;

import com.vickyshub.tax.common.TaxCgDto;
import com.vickyshub.tax.common.TaxPackDto;
import com.vickyshub.tax.common.TaxSlabRowDto;
import com.vickyshub.tax.common.TaxStockDto;
import com.vickyshub.tax.common.TaxTotalsDto;
import com.vickyshub.tax.dashboard.TaxTdsDto;
import com.vickyshub.tax.earning.TaxMonthDto;
import com.vickyshub.tax.rule.TaxRebateDto;
import com.vickyshub.tax.rule.TaxSlabDto;
import com.vickyshub.tax.year.TaxYearDto;

final class TaxPackCalc {

	private TaxPackCalc() {
	}

	static TaxPackDto pack(
			TaxYearCfg year,
			TaxYearDto d,
			TaxTotalsDto t2,
			String regime,
			boolean skipProp,
			double hpOld,
			double hpNew,
			double c80Itr,
			double c80Office,
			double nps1b,
			double nps2,
			double via,
			double prof,
			TaxCalc.OtherTotals oth,
			TaxStockDto stAll) {
		double std = "new".equals(regime) ? year.stdNew : year.stdOld;
		double hraEx = "old".equals(regime) ? t2.hraEx() : 0;
		double foodEx = ("new".equals(regime) && !year.foodNew) ? 0 : t2.foodEx();
		double hpAmt = skipProp ? 0 : ("new".equals(regime) ? hpNew : hpOld);
		double c80 = "old".equals(regime) ? (skipProp ? c80Office : c80Itr) : 0;
		double tta = ("old".equals(regime) && !skipProp) ? Math.min(oth.sb(), 10000) : 0;
		TaxStockDto st = skipProp ? TaxStockCalc.zeroStock() : stAll;
		TaxCgDto cg = TaxStockCalc.cgTax(year, st);
		double otherInc = skipProp ? 0 : oth.total() + st.dividends() + cg.otStNet();
		double gti = t2.gross() - Math.min(std, t2.gross()) - hraEx - foodEx - prof + hpAmt + otherInc;
		double ti = gti;
		if ("old".equals(regime)) {
			ti = gti - c80 - nps1b - nps2 - via - tta;
		}
		else {
			ti = gti - nps2;
		}
		ti = Math.max(0, Math.round(ti));
		List<TaxSlabDto> slabs = "new".equals(regime) ? year.newSlabs : year.oldSlabs;
		TaxRebateDto rebate = "new".equals(regime) ? year.rebateNew : year.rebateOld;
		SlabTax slab = slabTax(ti, slabs);
		double rebateAmt = ti <= rebate.limit() ? Math.min(slab.tax, rebate.max()) : 0;
		double after = Math.max(0, slab.tax - rebateAmt);
		if ("new".equals(regime) && ti > rebate.limit() && slab.tax > (ti - rebate.limit())) {
			after = ti - rebate.limit();
			rebateAmt = slab.tax - after;
		}
		double cess = (after + cg.special()) * 0.04;
		double total = Math.round(after + cg.special() + cess);
		return new TaxPackDto(
				std, hraEx, foodEx, gti, ti, slab.tax, rebateAmt, cess, total, slab.rows, hpAmt, c80,
				"old".equals(regime) ? nps1b : 0, nps2, "old".equals(regime) ? via : 0, otherInc, tta,
				st.dividends(), cg.otStNet(), cg, st);
	}

	static TaxTdsDto tdsPlan(TaxYearDto d, double tax, boolean includeAdvance) {
		List<String> months = List.of("April", "May", "June", "July", "August", "September", "October", "November", "December", "January", "February", "March");
		List<TaxMonthDto> rows = TaxNum.list(d.months());
		int last = -1;
		double recoveredTds = 0;
		for (int i = 0; i < rows.size(); i++) {
			double it = TaxNum.num(rows.get(i).it());
			recoveredTds += it;
			if (it > 0) {
				last = i;
			}
		}
		double adv = 0;
		if (includeAdvance) {
			for (var row : TaxNum.list(d.advance())) {
				adv += TaxNum.num(row.amount());
			}
		}
		double recovered = recoveredTds + adv;
		int leftMonths = 11 - last;
		String next = last < 11 ? months.get(last + 1) : null;
		double remain = Math.round(tax - recovered);
		double planned = leftMonths > 0 ? Math.round(remain / leftMonths) : 0;
		return new TaxTdsDto(last, last >= 0 ? months.get(last) : null, next, leftMonths, recoveredTds, adv, recovered, remain, planned);
	}

	private static SlabTax slabTax(double income, List<TaxSlabDto> slabs) {
		double tax = 0;
		double prev = 0;
		List<TaxSlabRowDto> rows = new ArrayList<>();
		double ti = Math.max(0, income);
		for (TaxSlabDto slab : slabs) {
			double upto = slab.upto() == null ? Double.POSITIVE_INFINITY : slab.upto();
			double amt = Math.max(0, Math.min(ti, upto) - prev);
			double piece = amt * TaxNum.num(slab.rate());
			if (amt > 0) {
				rows.add(new TaxSlabRowDto(amt, TaxNum.num(slab.rate()), piece));
			}
			tax += piece;
			prev = upto;
			if (ti <= upto) {
				break;
			}
		}
		return new SlabTax(tax, rows);
	}

	private record SlabTax(double tax, List<TaxSlabRowDto> rows) {
	}
}
