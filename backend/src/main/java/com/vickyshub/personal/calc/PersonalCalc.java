package com.vickyshub.personal.calc;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.vickyshub.personal.subscription.SubscriptionDto;
import com.vickyshub.personal.tax.TaxDto;
import com.vickyshub.personal.utility.UtilityDto;

@Component
public class PersonalCalc {

	public static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

	public LocalDate today() {
		return LocalDate.now(ZONE);
	}

	public String todayKey() {
		return today().toString();
	}

	public String currentMonth() {
		return todayKey().substring(0, 7);
	}

	public Integer daysUntil(LocalDate date) {
		if (date == null) {
			return null;
		}
		return (int) ChronoUnit.DAYS.between(today(), date);
	}

	public Integer daysUntil(String date) {
		return daysUntil(parseDate(date));
	}

	public LocalDate parseDate(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return LocalDate.parse(value.substring(0, Math.min(10, value.length())));
		}
		catch (Exception ex) {
			return null;
		}
	}

	public String dateText(LocalDate date) {
		return date == null ? "" : date.toString();
	}

	public boolean oneTime(String cycle) {
		return "onetime".equals(cycle) || "one-time".equals(cycle) || "once".equals(cycle);
	}

	public boolean prepaid(String cycle) {
		return "prepaid".equals(cycle) || "prepaid30".equals(cycle);
	}

	public int cycleMonths(String cycle) {
		if (oneTime(cycle)) {
			return 0;
		}
		if ("yearly".equals(cycle)) {
			return 12;
		}
		if ("quarterly".equals(cycle)) {
			return 3;
		}
		if ("bimonthly".equals(cycle)) {
			return 2;
		}
		return 1;
	}

	public LocalDate nextFromCycle(LocalDate from, String cycle, int days) {
		if (from == null || oneTime(cycle)) {
			return null;
		}
		if (prepaid(cycle)) {
			return days > 0 ? from.plusDays(days - 1L) : null;
		}
		return from.plusMonths(cycleMonths(cycle));
	}

	public LocalDate addMonths(LocalDate date, int months) {
		return date == null ? null : date.plusMonths(months);
	}

	public LocalDate addYears(LocalDate date, BigDecimal years) {
		if (date == null || years == null || years.compareTo(BigDecimal.ZERO) <= 0) {
			return null;
		}
		int months = years.multiply(BigDecimal.valueOf(12)).setScale(0, RoundingMode.HALF_UP).intValue();
		return date.plusMonths(months);
	}

	public boolean halfYearTax(String type) {
		return "Property tax".equals(type) || "Water tax".equals(type);
	}

	public String fyLabel(Integer fyStart) {
		if (fyStart == null || fyStart <= 0) {
			return "";
		}
		return "FY " + fyStart + "–" + String.valueOf(fyStart + 1).substring(2);
	}

	public String taxPeriodLabel(Integer fyStart, String half, String type) {
		if (fyStart == null) {
			return "";
		}
		if (halfYearTax(type) && half != null && !half.isBlank()) {
			String halfLabel = "H1".equals(half) ? "1st half · Apr – Sep" : "2nd half · Oct – Mar";
			return fyLabel(fyStart) + " · " + halfLabel;
		}
		return fyLabel(fyStart);
	}

	public String taxHalfEnd(Integer fyStart, String half) {
		if (fyStart == null) {
			return "";
		}
		return "H2".equals(half) ? (fyStart + 1) + "-03-31" : fyStart + "-09-30";
	}

	public int indianFyStartYear(LocalDate date) {
		LocalDate ref = date == null ? today() : date;
		return ref.getMonthValue() >= 4 ? ref.getYear() : ref.getYear() - 1;
	}

	public String currentTaxHalf() {
		return today().getMonthValue() >= 4 && today().getMonthValue() <= 9 ? "H1" : "H2";
	}

	public String prevMonth(String ym) {
		YearMonth month = YearMonth.parse(ym);
		return month.minusMonths(1).toString();
	}

	public String rentTargetMonth(String timing) {
		String ym = currentMonth();
		return "after".equals(timing) ? prevMonth(ym) : ym;
	}

	public String utilRole(UtilityDto bill, List<UtilityDto> family) {
		List<UtilityDto> ordered = new ArrayList<>(family);
		ordered.sort(Comparator.comparing(row -> {
			String start = row.startDate() == null || row.startDate().isBlank() ? nvl(row.lastPaid()) : row.startDate();
			return start;
		}));
		if (ordered.size() < 2) {
			return "current";
		}
		String today = todayKey();
		int currentIdx = -1;
		for (int i = 0; i < ordered.size(); i++) {
			UtilityDto row = ordered.get(i);
			String status = nvl(row.status());
			String nextDue = nvl(row.nextDue());
			if (!"stopped".equals(status) && (nextDue.isBlank() || nextDue.compareTo(today) >= 0)) {
				currentIdx = i;
				break;
			}
		}
		if (currentIdx < 0) {
			currentIdx = ordered.size() - 1;
		}
		int idx = -1;
		for (int i = 0; i < ordered.size(); i++) {
			if (nvl(bill.id()).equals(nvl(ordered.get(i).id()))) {
				idx = i;
				break;
			}
		}
		if (idx < currentIdx) {
			return "superseded";
		}
		if (idx > currentIdx) {
			return "upcoming";
		}
		return "current";
	}

	public boolean currentTax(TaxDto tax, List<TaxDto> family) {
		if (family.size() <= 1) {
			return true;
		}
		TaxDto latest = family.stream()
				.max(Comparator.comparing(row -> nvl(row.paidOn())))
				.orElse(tax);
		return nvl(tax.id()).equals(nvl(latest.id()));
	}

	public boolean currentSub(SubscriptionDto sub) {
		String status = nvl(sub.status());
		return !"paused".equals(status) && !"ended".equals(status) && !"stopped".equals(status);
	}

	public boolean currentUtil(UtilityDto util) {
		String status = nvl(util.status());
		return !"paused".equals(status) && !"ended".equals(status) && !"stopped".equals(status)
				&& !"superseded".equals(util.role());
	}

	public int utilDays(UtilityDto util) {
		if (util.validityDays() != null && util.validityDays() > 0) {
			return util.validityDays();
		}
		if ("prepaid30".equals(util.cycle())) {
			return 30;
		}
		return 0;
	}

	public double monthlyUtilAmount(UtilityDto util) {
		double amt = util.amount() == null ? 0 : util.amount().doubleValue();
		int days = utilDays(util);
		if (prepaid(util.cycle()) && days > 0) {
			return amt * 30d / days;
		}
		int months = cycleMonths(util.cycle());
		return months <= 0 ? amt : amt / months;
	}

	public BigDecimal money(Object value) {
		if (value == null || String.valueOf(value).isBlank()) {
			return BigDecimal.ZERO;
		}
		try {
			return new BigDecimal(String.valueOf(value));
		}
		catch (Exception ex) {
			return BigDecimal.ZERO;
		}
	}

	public double monthlySubAmount(String cycle, BigDecimal amount) {
		double amt = amount == null ? 0 : amount.doubleValue();
		if (oneTime(cycle)) {
			return 0;
		}
		if ("yearly".equals(cycle)) {
			return amt / 12d;
		}
		if ("quarterly".equals(cycle)) {
			return amt / 3d;
		}
		if ("bimonthly".equals(cycle)) {
			return amt / 2d;
		}
		return amt;
	}

	public String monthOf(String date) {
		return date != null && date.length() >= 7 ? date.substring(0, 7) : "";
	}

	public boolean within(String date, int days) {
		Integer left = daysUntil(date);
		return left != null && left <= days;
	}

	public boolean overdueDate(String date) {
		Integer left = daysUntil(date);
		return left != null && left < 0;
	}

	public boolean dueOrOverdue(String date) {
		Integer left = daysUntil(date);
		return left != null && left <= 0;
	}

	public String nvl(String value) {
		return value == null ? "" : value;
	}
}
