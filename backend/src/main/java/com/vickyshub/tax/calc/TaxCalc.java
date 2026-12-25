package com.vickyshub.tax.calc;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.vickyshub.tax.common.TaxComputeDto;
import com.vickyshub.tax.common.TaxDeclaredDto;
import com.vickyshub.tax.common.TaxPackDto;
import com.vickyshub.tax.common.TaxStockDto;
import com.vickyshub.tax.common.TaxTotalsDto;
import com.vickyshub.tax.dashboard.TaxDashboardDto;
import com.vickyshub.tax.deduction.TaxDeductionDto;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.earning.TaxMonthDto;
import com.vickyshub.tax.property.TaxPropertyDto;
import com.vickyshub.tax.year.TaxExtraDto;
import com.vickyshub.tax.year.TaxYearDto;

public final class TaxCalc {

	private TaxCalc() {
	}

	public static TaxComputeDto compute(TaxDocumentDto doc, String fy) {
		String key = fy == null || fy.isBlank() ? TaxNum.nvl(doc.fy(), "2026-27") : fy;
		TaxYearCfg yearCfg = TaxYearCfg.cfg(doc, key);
		TaxYearDto d = year(doc, key);
		TaxTotalsDto t = TaxSalaryCalc.totals(d);
		Map<String, TaxDeductionDto> c80 = copyDeductions(d.c80());
		setAd(c80, "pf", t.pf(), null);
		setAd(c80, "vpf", t.vpf(), null);
		double principal = TaxHouseCalc.propsPrincipal(d);
		setAd(c80, "hlPrincipal", principal, null);
		TaxExtraDto extra = extra(d);
		double prevHl = TaxNum.num(extra.houseLoanPrev());
		double rent = TaxNum.num(extra.rentPaid());
		List<TaxMonthDto> months = TaxSalaryCalc.withExemptions(d, yearCfg);
		TaxYearDto computedYear = withMonths(d, months, c80);
		TaxTotalsDto t2 = TaxSalaryCalc.totals(computedYear);
		double c80Salary = sumAd(c80, List.of("pf", "vpf", "ppf", "ssa", "nsc", "nscInt", "lic", "ulip", "tuition", "elss", "pension", "fd", "hlPrincipal", "npsCcd1"));
		double c80raw = c80Salary + prevHl;
		double c80Itr = Math.min(c80raw, 150000);
		double c80Office = Math.min(Math.max(0, c80Salary - principal), 150000);
		double via = sumAd(d.via(), List.of("medPrem", "medSr", "disabled", "medTreat"))
				+ TaxNum.num(extra.eduLoan())
				+ TaxNum.num(extra.donation());
		double nps1b = Math.min(sumAd(d.ccd(), List.of("nps1b")), 50000);
		double nps2 = sumAd(d.ccd(), List.of("nps2"));
		double hpOld = TaxHouseCalc.houseProperty(computedYear, "old");
		double hpNew = TaxHouseCalc.houseProperty(computedYear, "new");
		double prof = TaxSalaryCalc.ptOn(computedYear) ? t.pt() : 0;
		OtherTotals oth = TaxStockCalc.otherTotals(computedYear);
		TaxStockDto stAll = TaxStockCalc.stockTotals(computedYear);
		String regime = TaxNum.nvl(computedYear.regime(), "new");

		TaxPackDto used = TaxPackCalc.pack(yearCfg, computedYear, t2, regime, false, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		TaxPackDto office = TaxPackCalc.pack(yearCfg, computedYear, t2, regime, true, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		TaxPackDto neu = TaxPackCalc.pack(yearCfg, computedYear, t2, "new", false, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		TaxPackDto old = TaxPackCalc.pack(yearCfg, computedYear, t2, "old", false, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		TaxPackDto officeNew = TaxPackCalc.pack(yearCfg, computedYear, t2, "new", true, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		TaxPackDto officeOld = TaxPackCalc.pack(yearCfg, computedYear, t2, "old", true, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);

		TaxDeclaredDto declared = new TaxDeclaredDto(
				c80raw, c80Itr, Math.max(0, c80Salary - principal), nps1b, nps2, via,
				t2.hraEx(), t2.foodEx(), t.pf(), rent, hpOld < 0 ? Math.abs(hpOld) : 0, oth.total(), Math.min(oth.sb(), 10000));
		return new TaxComputeDto(
				key, t2, used, office, neu, old, officeNew, officeOld, c80raw,
				TaxHouseCalc.houseProperty(computedYear, regime), declared, TaxPackCalc.tdsPlan(computedYear, office.total(), false), months);
	}

	public static TaxDashboardDto dashboard(TaxDocumentDto doc) {
		TaxComputeDto computed = compute(doc, TaxNum.nvl(doc.fy(), "2026-27"));
		double newTax = computed.officeNew().total();
		double oldTax = computed.officeOld().total();
		boolean empty = TaxNum.list(doc.holdings()).isEmpty() && (doc.years() == null || doc.years().isEmpty());
		return new TaxDashboardDto(computed.fy(), newTax, oldTax, newTax <= oldTax ? "new" : "old", computed.tds(), empty);
	}

	public static boolean loanOn(TaxPropertyDto prop) {
		return TaxHouseCalc.loanOn(prop);
	}

	static TaxYearDto year(TaxDocumentDto doc, String fy) {
		if (doc.years() != null && doc.years().get(fy) != null) {
			return doc.years().get(fy);
		}
		return emptyYear();
	}

	static TaxYearDto emptyYear() {
		return new TaxYearDto("new", "", false, false, true, null, 0, false,
				new TaxExtraDto(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
				Map.of(), List.of(), Map.of(), Map.of(), Map.of(), Map.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
				null, null, null, null, null, null);
	}

	static TaxYearDto withMonths(TaxYearDto d, List<TaxMonthDto> months, Map<String, TaxDeductionDto> c80) {
		return new TaxYearDto(d.regime(), d.employer(), d.metro(), d.foodAddToGross(), d.ptDeduct(), d.actualTill(),
				d.takeHomeMonth(), d.propsSeeded(), d.extra(), d.earnCols(), months, d.def(), c80, d.via(), d.ccd(),
				d.props(), d.sales(), d.dividends(), d.advance(), d.otherIncome(), d.newSlabs(), d.oldSlabs(),
				d.stdNew(), d.stdOld(), d.foodCap(), d.foodNew());
	}

	static TaxExtraDto extra(TaxYearDto d) {
		return d.extra() == null
				? new TaxExtraDto(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
				: d.extra();
	}

	private static void setAd(Map<String, TaxDeductionDto> section, String key, Double a, Double d) {
		TaxDeductionDto row = section.getOrDefault(key, new TaxDeductionDto(BigDecimal.ZERO, BigDecimal.ZERO, null));
		section.put(key, new TaxDeductionDto(a != null ? TaxNum.bd(a) : row.a(), d != null ? TaxNum.bd(d) : row.d(), row.pe()));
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
			total += TaxNum.num(row.a()) + TaxNum.num(row.d()) + TaxNum.num(row.pe());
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

	record OtherTotals(double total, double sb) {
	}
}
