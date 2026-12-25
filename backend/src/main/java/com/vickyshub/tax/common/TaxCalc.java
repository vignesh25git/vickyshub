package com.vickyshub.tax.common;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.vickyshub.tax.dashboard.TaxDashboardDto;
import com.vickyshub.tax.dashboard.TaxTdsDto;
import com.vickyshub.tax.deduction.TaxDeductionDto;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.earning.TaxMonthDto;
import com.vickyshub.tax.income.TaxOtherIncomeDto;
import com.vickyshub.tax.property.TaxPropertyDto;
import com.vickyshub.tax.rule.TaxFyRuleDto;
import com.vickyshub.tax.rule.TaxRebateDto;
import com.vickyshub.tax.rule.TaxSlabDto;
import com.vickyshub.tax.sale.TaxSaleDto;
import com.vickyshub.tax.year.TaxExtraDto;
import com.vickyshub.tax.year.TaxYearDto;

public final class TaxCalc {

	private TaxCalc() {
	}

	public static TaxComputeDto compute(TaxDocumentDto doc, String fy) {
		String key = fy == null || fy.isBlank() ? nvl(doc.fy(), "2026-27") : fy;
		YearCfg yearCfg = cfg(doc, key);
		TaxYearDto d = year(doc, key);
		TaxTotalsDto t = totals(d);
		Map<String, TaxDeductionDto> c80 = copyDeductions(d.c80());
		setAd(c80, "pf", t.pf(), null);
		setAd(c80, "vpf", t.vpf(), null);
		double principal = propsPrincipal(d);
		setAd(c80, "hlPrincipal", principal, null);
		TaxExtraDto extra = extra(d);
		double prevHl = num(extra.houseLoanPrev());
		double rent = num(extra.rentPaid());
		List<TaxMonthDto> months = new ArrayList<>();
		for (TaxMonthDto month : list(d.months())) {
			months.add(new TaxMonthDto(
					month.basic(), month.hra(), month.special(), month.conveyance(), month.medical(),
					month.payout(), month.arrears(), month.food(), month.pf(), month.vpf(), month.pt(), month.it(),
					bd(hraMonth(month, rent, bool(d.metro()))),
					bd(Math.min(num(month.food()), yearCfg.foodCap))));
		}
		TaxYearDto computedYear = withMonths(d, months, c80);
		TaxTotalsDto t2 = totals(computedYear);
		double c80Salary = sumAd(c80, List.of("pf", "vpf", "ppf", "ssa", "nsc", "nscInt", "lic", "ulip", "tuition", "elss", "pension", "fd", "hlPrincipal", "npsCcd1"));
		double c80raw = c80Salary + prevHl;
		double c80Itr = Math.min(c80raw, 150000);
		double c80Office = Math.min(Math.max(0, c80Salary - principal), 150000);
		double via = sumAd(d.via(), List.of("medPrem", "medSr", "disabled", "medTreat"))
				+ num(extra.eduLoan())
				+ num(extra.donation());
		double nps1b = Math.min(sumAd(d.ccd(), List.of("nps1b")), 50000);
		double nps2 = sumAd(d.ccd(), List.of("nps2"));
		double hpOld = houseProperty(computedYear, "old");
		double hpNew = houseProperty(computedYear, "new");
		double prof = ptOn(computedYear) ? t.pt() : 0;
		OtherTotals oth = otherTotals(computedYear);
		TaxStockDto stAll = stockTotals(computedYear);
		String regime = nvl(computedYear.regime(), "new");

		TaxPackDto used = pack(yearCfg, computedYear, t2, regime, false, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		TaxPackDto office = pack(yearCfg, computedYear, t2, regime, true, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		TaxPackDto neu = pack(yearCfg, computedYear, t2, "new", false, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		TaxPackDto old = pack(yearCfg, computedYear, t2, "old", false, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		TaxPackDto officeNew = pack(yearCfg, computedYear, t2, "new", true, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		TaxPackDto officeOld = pack(yearCfg, computedYear, t2, "old", true, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);

		TaxDeclaredDto declared = new TaxDeclaredDto(
				c80raw, c80Itr, Math.max(0, c80Salary - principal), nps1b, nps2, via,
				t2.hraEx(), t2.foodEx(), t.pf(), rent, hpOld < 0 ? Math.abs(hpOld) : 0, oth.total, Math.min(oth.sb, 10000));
		return new TaxComputeDto(
				key, t2, used, office, neu, old, officeNew, officeOld, c80raw,
				houseProperty(computedYear, regime), declared, tdsPlan(computedYear, office.total(), false), months);
	}

	public static TaxDashboardDto dashboard(TaxDocumentDto doc) {
		TaxComputeDto computed = compute(doc, nvl(doc.fy(), "2026-27"));
		double newTax = computed.officeNew().total();
		double oldTax = computed.officeOld().total();
		boolean empty = list(doc.holdings()).isEmpty() && (doc.years() == null || doc.years().isEmpty());
		return new TaxDashboardDto(computed.fy(), newTax, oldTax, newTax <= oldTax ? "new" : "old", computed.tds(), empty);
	}

	private static TaxPackDto pack(
			YearCfg year,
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
			OtherTotals oth,
			TaxStockDto stAll) {
		double std = "new".equals(regime) ? year.stdNew : year.stdOld;
		double hraEx = "old".equals(regime) ? t2.hraEx() : 0;
		double foodEx = ("new".equals(regime) && !year.foodNew) ? 0 : t2.foodEx();
		double hpAmt = skipProp ? 0 : ("new".equals(regime) ? hpNew : hpOld);
		double c80 = "old".equals(regime) ? (skipProp ? c80Office : c80Itr) : 0;
		double tta = ("old".equals(regime) && !skipProp) ? Math.min(oth.sb, 10000) : 0;
		TaxStockDto st = skipProp ? zeroStock() : stAll;
		TaxCgDto cg = cgTax(year, st);
		double otherInc = skipProp ? 0 : oth.total + st.dividends() + cg.otStNet();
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

	private static YearCfg cfg(TaxDocumentDto doc, String fy) {
		YearCfg listed = defaultYear(fy);
		TaxFyRuleDto extra = doc.extraYears() == null ? null : doc.extraYears().get(fy);
		if (extra != null) {
			listed.apply(extra);
		}
		TaxYearDto d = year(doc, fy);
		if (d.newSlabs() != null) {
			listed.newSlabs = d.newSlabs();
		}
		if (d.oldSlabs() != null) {
			listed.oldSlabs = d.oldSlabs();
		}
		if (d.stdNew() != null) {
			listed.stdNew = num(d.stdNew());
		}
		if (d.stdOld() != null) {
			listed.stdOld = num(d.stdOld());
		}
		if (d.foodCap() != null) {
			listed.foodCap = num(d.foodCap());
		}
		if (d.foodNew() != null) {
			listed.foodNew = d.foodNew();
		}
		return listed;
	}

	private static YearCfg defaultYear(String fy) {
		int start = 2026;
		try {
			start = Integer.parseInt(fy.substring(0, 4));
		}
		catch (Exception ignored) {
		}
		YearCfg year = new YearCfg();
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

	private static TaxTotalsDto totals(TaxYearDto d) {
		double basic = 0, hra = 0, special = 0, conveyance = 0, medical = 0, payout = 0, arrears = 0;
		double food = 0, pf = 0, vpf = 0, pt = 0, it = 0, hraEx = 0, foodEx = 0;
		for (TaxMonthDto month : list(d.months())) {
			basic += num(month.basic());
			hra += num(month.hra());
			special += num(month.special());
			conveyance += num(month.conveyance());
			medical += num(month.medical());
			payout += num(month.payout());
			arrears += num(month.arrears());
			food += num(month.food());
			pf += num(month.pf());
			vpf += num(month.vpf());
			pt += num(month.pt());
			it += num(month.it());
			hraEx += num(month.hraEx());
			foodEx += num(month.foodEx());
		}
		double grossCore = basic + hra + special + conveyance + medical + payout + arrears;
		double gross = grossCore + (bool(d.foodAddToGross()) ? food : 0);
		return new TaxTotalsDto(basic, hra, special, conveyance, medical, payout, arrears, food, pf, vpf, pt, it, hraEx, foodEx, grossCore, gross);
	}

	private static double hraMonth(TaxMonthDto month, double rentAnnual, boolean metro) {
		double rent = rentAnnual / 12d;
		double hra = num(month.hra());
		double basic = num(month.basic());
		if (hra == 0 || rent == 0 || basic == 0) {
			return 0;
		}
		return Math.max(0, Math.min(hra, Math.min(Math.max(0, rent - 0.1 * basic), (metro ? 0.5 : 0.4) * basic)));
	}

	private static double houseProperty(TaxYearDto d, String regime) {
		double letNet = 0;
		double selfInterest = 0;
		for (TaxPropertyDto prop : list(d.props())) {
			if (prop.inCalc() != null && !bool(prop.inCalc())) {
				continue;
			}
			double interest = loanOn(prop) ? num(prop.interest()) : 0;
			if ("self".equals(prop.type())) {
				selfInterest += interest;
				continue;
			}
			double nav = Math.max(0, num(prop.rent()) - num(prop.muni()));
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

	public static boolean loanOn(TaxPropertyDto prop) {
		if (prop.hasLoan() != null && !bool(prop.hasLoan())) {
			return false;
		}
		return bool(prop.hasLoan()) || num(prop.interest()) > 0 || num(prop.principal()) > 0;
	}

	private static double propsPrincipal(TaxYearDto d) {
		double total = 0;
		for (TaxPropertyDto prop : list(d.props())) {
			if ((prop.inCalc() == null || bool(prop.inCalc())) && loanOn(prop)) {
				total += num(prop.principal());
			}
		}
		return total;
	}

	private static OtherTotals otherTotals(TaxYearDto d) {
		double total = 0;
		double sb = 0;
		for (TaxOtherIncomeDto row : list(d.otherIncome())) {
			total += num(row.amount());
			if (bool(row.tta())) {
				sb += num(row.amount());
			}
		}
		return new OtherTotals(total, sb);
	}

	private static TaxStockDto stockTotals(TaxYearDto d) {
		double dividends = 0, eqSt = 0, eqLt = 0, otSt = 0, otLt = 0;
		for (var row : list(d.dividends())) {
			dividends += num(row.amount());
		}
		for (TaxSaleDto row : list(d.sales())) {
			double gain = num(row.sale()) - num(row.cost());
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

	private static TaxStockDto zeroStock() {
		return new TaxStockDto(0d, 0d, 0d, 0d, 0d);
	}

	private static TaxCgDto cgTax(YearCfg year, TaxStockDto st) {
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

	private static SlabTax slabTax(double income, List<TaxSlabDto> slabs) {
		double tax = 0;
		double prev = 0;
		List<TaxSlabRowDto> rows = new ArrayList<>();
		double ti = Math.max(0, income);
		for (TaxSlabDto slab : slabs) {
			double upto = slab.upto() == null ? Double.POSITIVE_INFINITY : slab.upto();
			double amt = Math.max(0, Math.min(ti, upto) - prev);
			double piece = amt * num(slab.rate());
			if (amt > 0) {
				rows.add(new TaxSlabRowDto(amt, num(slab.rate()), piece));
			}
			tax += piece;
			prev = upto;
			if (ti <= upto) {
				break;
			}
		}
		return new SlabTax(tax, rows);
	}

	private static TaxTdsDto tdsPlan(TaxYearDto d, double tax, boolean includeAdvance) {
		List<String> months = List.of("April", "May", "June", "July", "August", "September", "October", "November", "December", "January", "February", "March");
		List<TaxMonthDto> rows = list(d.months());
		int last = -1;
		double recoveredTds = 0;
		for (int i = 0; i < rows.size(); i++) {
			double it = num(rows.get(i).it());
			recoveredTds += it;
			if (it > 0) {
				last = i;
			}
		}
		double adv = 0;
		if (includeAdvance) {
			for (var row : list(d.advance())) {
				adv += num(row.amount());
			}
		}
		double recovered = recoveredTds + adv;
		int leftMonths = 11 - last;
		String next = last < 11 ? months.get(last + 1) : null;
		double remain = Math.round(tax - recovered);
		double planned = leftMonths > 0 ? Math.round(remain / leftMonths) : 0;
		return new TaxTdsDto(last, last >= 0 ? months.get(last) : null, next, leftMonths, recoveredTds, adv, recovered, remain, planned);
	}

	private static boolean ptOn(TaxYearDto d) {
		return d.ptDeduct() == null || bool(d.ptDeduct());
	}

	private static void setAd(Map<String, TaxDeductionDto> section, String key, Double a, Double d) {
		TaxDeductionDto row = section.getOrDefault(key, new TaxDeductionDto(BigDecimal.ZERO, BigDecimal.ZERO, null));
		section.put(key, new TaxDeductionDto(a != null ? bd(a) : row.a(), d != null ? bd(d) : row.d(), row.pe()));
	}

	private static double sumAd(Map<String, TaxDeductionDto> section, List<String> keys) {
		double total = 0;
		if (section == null) {
			return 0;
		}
		for (String key : keys) {
			TaxDeductionDto row = section.get(key);
			if (row == null) {
				continue;
			}
			total += num(row.a()) + num(row.d()) + num(row.pe());
		}
		return total;
	}

	private static Map<String, TaxDeductionDto> copyDeductions(Map<String, TaxDeductionDto> source) {
		Map<String, TaxDeductionDto> copy = new LinkedHashMap<>();
		if (source != null) {
			copy.putAll(source);
		}
		return copy;
	}

	private static TaxYearDto year(TaxDocumentDto doc, String fy) {
		if (doc.years() != null && doc.years().get(fy) != null) {
			return doc.years().get(fy);
		}
		return emptyYear();
	}

	private static TaxYearDto emptyYear() {
		return new TaxYearDto("new", "", false, false, true, null, 0, false,
				new TaxExtraDto(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
				Map.of(), List.of(), Map.of(), Map.of(), Map.of(), Map.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
				null, null, null, null, null, null);
	}

	private static TaxYearDto withMonths(TaxYearDto d, List<TaxMonthDto> months, Map<String, TaxDeductionDto> c80) {
		return new TaxYearDto(d.regime(), d.employer(), d.metro(), d.foodAddToGross(), d.ptDeduct(), d.actualTill(),
				d.takeHomeMonth(), d.propsSeeded(), d.extra(), d.earnCols(), months, d.def(), c80, d.via(), d.ccd(),
				d.props(), d.sales(), d.dividends(), d.advance(), d.otherIncome(), d.newSlabs(), d.oldSlabs(),
				d.stdNew(), d.stdOld(), d.foodCap(), d.foodNew());
	}

	private static TaxExtraDto extra(TaxYearDto d) {
		return d.extra() == null
				? new TaxExtraDto(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
				: d.extra();
	}

	static double num(Object value) {
		if (value == null || String.valueOf(value).isBlank()) {
			return 0;
		}
		try {
			return Math.max(0, Double.parseDouble(String.valueOf(value).replace(",", "")));
		}
		catch (Exception ex) {
			return 0;
		}
	}

	static boolean bool(Object value) {
		if (value instanceof Boolean flag) {
			return flag;
		}
		return "true".equalsIgnoreCase(String.valueOf(value));
	}

	private static BigDecimal bd(double value) {
		return BigDecimal.valueOf(value);
	}

	private static String nvl(String value, String fallback) {
		return value == null || value.isBlank() ? fallback : value;
	}

	private static <T> List<T> list(List<T> value) {
		return value == null ? List.of() : value;
	}

	private static final class YearCfg {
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

		void apply(TaxFyRuleDto extra) {
			if (extra.stdNew() != null) {
				stdNew = num(extra.stdNew());
			}
			if (extra.stdOld() != null) {
				stdOld = num(extra.stdOld());
			}
			if (extra.rebateNew() != null) {
				rebateNew = extra.rebateNew();
			}
			if (extra.rebateOld() != null) {
				rebateOld = extra.rebateOld();
			}
			if (extra.foodCap() != null) {
				foodCap = num(extra.foodCap());
			}
			if (extra.foodNew() != null) {
				foodNew = extra.foodNew();
			}
			if (extra.stcgEq() != null) {
				stcgEq = num(extra.stcgEq());
			}
			if (extra.ltcgEq() != null) {
				ltcgEq = num(extra.ltcgEq());
			}
			if (extra.ltcgEx() != null) {
				ltcgEx = num(extra.ltcgEx());
			}
			if (extra.ltcgOt() != null) {
				ltcgOt = num(extra.ltcgOt());
			}
			if (extra.newSlabs() != null) {
				newSlabs = extra.newSlabs();
			}
			if (extra.oldSlabs() != null) {
				oldSlabs = extra.oldSlabs();
			}
		}
	}

	private record OtherTotals(double total, double sb) {
	}

	private record SlabTax(double tax, List<TaxSlabRowDto> rows) {
	}
}
