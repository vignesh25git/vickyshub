package com.vickyshub.tax.board;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.vickyshub.tax.calc.TaxCalcView;
import com.vickyshub.tax.dashboard.TaxTdsDto;
import com.vickyshub.tax.earning.TaxMonthDto;
import com.vickyshub.tax.year.TaxYearDto;

final class TaxTakeHomeCalc {

	private static final List<String> MONTHS = List.of("April", "May", "June", "July", "August", "September", "October", "November", "December", "January", "February", "March");

	private TaxTakeHomeCalc() {
	}

	static TaxTakeHomeDto slip(TaxYearDto year, TaxCfgViewDto cfg, TaxTdsDto plan, Integer monthIndex) {
		int idx = monthIndex == null ? (year.takeHomeMonth() == null ? 0 : year.takeHomeMonth()) : monthIndex;
		idx = Math.min(Math.max(0, idx), 11);
		List<TaxMonthDto> months = year.months() == null ? List.of() : year.months();
		TaxMonthDto month = idx < months.size() ? months.get(idx) : null;
		int fyStart = cfg.start() == null ? 2026 : cfg.start();
		int calYear = idx < 9 ? fyStart : fyStart + 1;
		int calMonth = ((3 + idx) % 12) + 1;
		LocalDate payDate = YearMonth.of(calYear, calMonth).atEndOfMonth();
		boolean paid = !LocalDate.now().isBefore(payDate);
		String payTxt = payDate.format(DateTimeFormatter.ofPattern("d MMM yyyy"));
		List<TaxSlipRowDto> earn = new ArrayList<>();
		double earnTot = add(earn, "Basic", month, TaxMonthDto::basic, true);
		earnTot += add(earn, "House Rent Allowance", month, TaxMonthDto::hra, true);
		earnTot += add(earn, "Conveyance Allowance", month, TaxMonthDto::conveyance, true);
		earnTot += add(earn, "Special Allowance", month, TaxMonthDto::special, true);
		earnTot += add(earn, "Medical Allowance", month, TaxMonthDto::medical, colOn(year, "medical"));
		earnTot += add(earn, "Special Payout", month, TaxMonthDto::payout, colOn(year, "payout"));
		earnTot += add(earn, "Arrears (Gross)", month, TaxMonthDto::arrears, colOn(year, "arrears"));
		if (Boolean.TRUE.equals(year.foodAddToGross()) && colOn(year, "food")) {
			earnTot += add(earn, "Food", month, TaxMonthDto::food, true);
		}
		boolean showPt = colOn(year, "pt");
		double pt = showPt ? num(month, TaxMonthDto::pt) : 0;
		double pf = colOn(year, "pf") ? num(month, TaxMonthDto::pf) : 0;
		double vpf = colOn(year, "vpf") ? num(month, TaxMonthDto::vpf) : 0;
		double tds = num(month, TaxMonthDto::it);
		boolean planned = !paid && tds == 0 && plan.last() != null && idx > plan.last() && plan.planned() != null && plan.planned() > 0;
		if (planned) {
			tds = Math.max(0, plan.planned());
		}
		List<TaxSlipRowDto> ded = new ArrayList<>();
		if (showPt) {
			ded.add(new TaxSlipRowDto("Profession tax", pt));
		}
		if (colOn(year, "pf")) {
			ded.add(new TaxSlipRowDto("Provident fund — employee contribution", pf));
		}
		if (vpf > 0) {
			ded.add(new TaxSlipRowDto("Voluntary provident fund", vpf));
		}
		ded.add(new TaxSlipRowDto(planned ? "TDS (planned — not yet entered)" : "TDS (tax deducted at source)", tds));
		double dedTot = pt + pf + vpf + tds;
		String title = MONTHS.get(idx) + " — " + (paid ? "take home · paid on " + payTxt : "expected take home · due " + payTxt);
		boolean ptOn = year.ptDeduct() == null || Boolean.TRUE.equals(year.ptDeduct());
		return new TaxTakeHomeDto(idx, MONTHS.get(idx), paid, payTxt, title, earn, ded, earnTot, dedTot, earnTot - dedTot, planned, ptOn);
	}

	private static double add(List<TaxSlipRowDto> rows, String label, TaxMonthDto month, java.util.function.Function<TaxMonthDto, java.math.BigDecimal> getter, boolean show) {
		if (!show) {
			return 0;
		}
		double value = num(month, getter);
		if (!"Basic".equals(label) && !"House Rent Allowance".equals(label) && !"Conveyance Allowance".equals(label) && !"Special Allowance".equals(label) && value == 0) {
			return 0;
		}
		rows.add(new TaxSlipRowDto(label, value));
		return value;
	}

	private static double num(TaxMonthDto month, java.util.function.Function<TaxMonthDto, java.math.BigDecimal> getter) {
		return month == null ? 0 : TaxCalcView.num(getter.apply(month));
	}

	private static boolean colOn(TaxYearDto year, String key) {
		Map<String, Boolean> cols = year.earnCols();
		return cols == null || cols.get(key) == null || Boolean.TRUE.equals(cols.get(key));
	}
}
