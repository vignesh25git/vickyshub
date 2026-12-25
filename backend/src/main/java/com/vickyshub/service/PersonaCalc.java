package com.vickyshub.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class PersonaCalc {

	static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

	private PersonaCalc() {
	}

	static LocalDate today() {
		return LocalDate.now(ZONE);
	}

	static String todayKey() {
		return today().toString();
	}

	static String currentMonth() {
		return todayKey().substring(0, 7);
	}

	static Integer daysUntil(LocalDate date) {
		if (date == null) {
			return null;
		}
		return (int) ChronoUnit.DAYS.between(today(), date);
	}

	static Integer daysUntil(String date) {
		return daysUntil(parseDate(date));
	}

	static LocalDate parseDate(String value) {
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

	static String dateText(LocalDate date) {
		return date == null ? "" : date.toString();
	}

	static boolean oneTime(String cycle) {
		return "onetime".equals(cycle) || "one-time".equals(cycle) || "once".equals(cycle);
	}

	static boolean prepaid(String cycle) {
		return "prepaid".equals(cycle) || "prepaid30".equals(cycle);
	}

	static int cycleMonths(String cycle) {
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

	static LocalDate nextFromCycle(LocalDate from, String cycle, int days) {
		if (from == null || oneTime(cycle)) {
			return null;
		}
		if (prepaid(cycle)) {
			return days > 0 ? from.plusDays(days - 1L) : null;
		}
		return from.plusMonths(cycleMonths(cycle));
	}

	static LocalDate addMonths(LocalDate date, int months) {
		return date == null ? null : date.plusMonths(months);
	}

	static LocalDate addYears(LocalDate date, BigDecimal years) {
		if (date == null || years == null || years.compareTo(BigDecimal.ZERO) <= 0) {
			return null;
		}
		int months = years.multiply(BigDecimal.valueOf(12)).setScale(0, RoundingMode.HALF_UP).intValue();
		return date.plusMonths(months);
	}

	static boolean halfYearTax(String type) {
		return "Property tax".equals(type) || "Water tax".equals(type);
	}

	static String fyLabel(Integer fyStart) {
		if (fyStart == null || fyStart <= 0) {
			return "";
		}
		return "FY " + fyStart + "–" + String.valueOf(fyStart + 1).substring(2);
	}

	static String taxPeriodLabel(Integer fyStart, String half, String type) {
		if (fyStart == null) {
			return "";
		}
		if (halfYearTax(type) && half != null && !half.isBlank()) {
			String halfLabel = "H1".equals(half) ? "1st half · Apr – Sep" : "2nd half · Oct – Mar";
			return fyLabel(fyStart) + " · " + halfLabel;
		}
		return fyLabel(fyStart);
	}

	static String taxHalfEnd(Integer fyStart, String half) {
		if (fyStart == null) {
			return "";
		}
		return "H2".equals(half) ? (fyStart + 1) + "-03-31" : fyStart + "-09-30";
	}

	static int indianFyStartYear(LocalDate date) {
		LocalDate ref = date == null ? today() : date;
		return ref.getMonthValue() >= 4 ? ref.getYear() : ref.getYear() - 1;
	}

	static String prevMonth(String ym) {
		YearMonth month = YearMonth.parse(ym);
		return month.minusMonths(1).toString();
	}

	static String rentTargetMonth(String timing) {
		String ym = currentMonth();
		return "after".equals(timing) ? prevMonth(ym) : ym;
	}

	static boolean billingSpansMonths(int startDay, int endDay, int statementDay) {
		if (startDay > endDay) {
			return true;
		}
		if (startDay == 1 && endDay >= 28) {
			return false;
		}
		return startDay < endDay && endDay == statementDay;
	}

	static LocalDate dateFromDay(String ym, int day) {
		YearMonth month = YearMonth.parse(ym);
		int dim = month.lengthOfMonth();
		int safe = Math.min(Math.max(1, day), dim);
		return month.atDay(safe);
	}

	static Map<String, String> billingPeriod(int startDay, int endDay, int statementDay, String periodKey) {
		String ym = periodKey == null || periodKey.isBlank() ? currentMonth() : periodKey;
		LocalDate start;
		LocalDate end;
		if (billingSpansMonths(startDay, endDay, statementDay)) {
			start = dateFromDay(prevMonth(ym), startDay);
			end = dateFromDay(ym, endDay);
		}
		else {
			start = dateFromDay(ym, startDay);
			end = dateFromDay(ym, endDay);
		}
		Map<String, String> out = new LinkedHashMap<>();
		out.put("start", start.toString());
		out.put("end", end.toString());
		return out;
	}

	static Map<String, Object> openCycle(
			String cardCode,
			int statementDay,
			int graceDays,
			int startDay,
			int endDay,
			List<String> paidPeriods) {
		LocalDate today = today();
		for (int off = -2; off <= 3; off++) {
			YearMonth month = YearMonth.from(today).plusMonths(off);
			String ym = month.toString();
			LocalDate stmt = dateFromDay(ym, statementDay);
			LocalDate due = stmt.plusDays(graceDays);
			if (paidPeriods.contains(ym)) {
				continue;
			}
			Integer left = daysUntil(due);
			if (left != null && left >= -60) {
				return cycleMap(ym, stmt, due, startDay, endDay, statementDay);
			}
		}
		String ym = YearMonth.from(today).toString();
		LocalDate stmt = dateFromDay(ym, statementDay);
		return cycleMap(ym, stmt, stmt.plusDays(graceDays), startDay, endDay, statementDay);
	}

	private static Map<String, Object> cycleMap(
			String ym,
			LocalDate stmt,
			LocalDate due,
			int startDay,
			int endDay,
			int statementDay) {
		Map<String, String> period = billingPeriod(startDay, endDay, statementDay, ym);
		Map<String, Object> cycle = new LinkedHashMap<>();
		cycle.put("periodKey", ym);
		cycle.put("statementDate", stmt.toString());
		cycle.put("dueDate", due.toString());
		cycle.put("billingStart", period.get("start"));
		cycle.put("billingEnd", period.get("end"));
		return cycle;
	}

	static String utilRole(Map<String, Object> bill, List<Map<String, Object>> family) {
		List<Map<String, Object>> ordered = new ArrayList<>(family);
		ordered.sort(Comparator.comparing(row -> String.valueOf(row.getOrDefault("startDate", row.getOrDefault("lastPaid", "")))));
		if (ordered.size() < 2) {
			return "current";
		}
		String today = todayKey();
		int currentIdx = -1;
		for (int i = 0; i < ordered.size(); i++) {
			Map<String, Object> row = ordered.get(i);
			String status = String.valueOf(row.getOrDefault("status", ""));
			String nextDue = String.valueOf(row.getOrDefault("nextDue", ""));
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
			if (String.valueOf(bill.get("id")).equals(String.valueOf(ordered.get(i).get("id")))) {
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

	static boolean currentTax(Map<String, Object> tax, List<Map<String, Object>> family) {
		if (family.size() <= 1) {
			return true;
		}
		Map<String, Object> latest = family.stream()
				.max(Comparator.comparing(row -> String.valueOf(row.getOrDefault("paidOn", ""))))
				.orElse(tax);
		return String.valueOf(tax.get("id")).equals(String.valueOf(latest.get("id")));
	}

	static BigDecimal money(Object value) {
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

	static double monthlySubAmount(String cycle, BigDecimal amount) {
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
}
