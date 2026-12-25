package com.vickyshub.personal.calc;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Component;

import com.vickyshub.personal.card.CardCycleDto;

@Component
public class PersonalCardCalc {

	private final PersonalCalc calc;

	public PersonalCardCalc(PersonalCalc calc) {
		this.calc = calc;
	}

	public boolean billingSpansMonths(int startDay, int endDay, int statementDay) {
		if (startDay > endDay) {
			return true;
		}
		if (startDay == 1 && endDay >= 28) {
			return false;
		}
		return startDay < endDay && endDay == statementDay;
	}

	public LocalDate dateFromDay(String ym, int day) {
		YearMonth month = YearMonth.parse(ym);
		int dim = month.lengthOfMonth();
		int safe = Math.min(Math.max(1, day), dim);
		return month.atDay(safe);
	}

	public CardCycleDto billingPeriod(int startDay, int endDay, int statementDay, String periodKey) {
		String ym = periodKey == null || periodKey.isBlank() ? calc.currentMonth() : periodKey;
		LocalDate start;
		LocalDate end;
		if (billingSpansMonths(startDay, endDay, statementDay)) {
			start = dateFromDay(calc.prevMonth(ym), startDay);
			end = dateFromDay(ym, endDay);
		}
		else {
			start = dateFromDay(ym, startDay);
			end = dateFromDay(ym, endDay);
		}
		return new CardCycleDto(ym, "", "", start.toString(), end.toString());
	}

	public CardCycleDto openCycle(
			String cardCode,
			int statementDay,
			int graceDays,
			int startDay,
			int endDay,
			List<String> paidPeriods) {
		LocalDate today = calc.today();
		for (int off = -2; off <= 3; off++) {
			YearMonth month = YearMonth.from(today).plusMonths(off);
			String ym = month.toString();
			LocalDate stmt = dateFromDay(ym, statementDay);
			LocalDate due = stmt.plusDays(graceDays);
			if (paidPeriods.contains(ym)) {
				continue;
			}
			Integer left = calc.daysUntil(due);
			if (left != null && left >= -60) {
				return cycleMap(ym, stmt, due, startDay, endDay, statementDay);
			}
		}
		String ym = YearMonth.from(today).toString();
		LocalDate stmt = dateFromDay(ym, statementDay);
		return cycleMap(ym, stmt, stmt.plusDays(graceDays), startDay, endDay, statementDay);
	}

	private CardCycleDto cycleMap(
			String ym,
			LocalDate stmt,
			LocalDate due,
			int startDay,
			int endDay,
			int statementDay) {
		CardCycleDto period = billingPeriod(startDay, endDay, statementDay, ym);
		return new CardCycleDto(ym, stmt.toString(), due.toString(), period.billingStart(), period.billingEnd());
	}

	public String billingLabel(String start, String end) {
		LocalDate from = calc.parseDate(start);
		LocalDate to = calc.parseDate(end);
		if (from == null || to == null) {
			return "—";
		}
		String startStr = from.format(java.time.format.DateTimeFormatter.ofPattern("MMMM d", java.util.Locale.US));
		if (from.getMonth() == to.getMonth() && from.getYear() == to.getYear()) {
			return startStr + " – " + to.getDayOfMonth();
		}
		return startStr + " – " + to.format(java.time.format.DateTimeFormatter.ofPattern("MMM d", java.util.Locale.US));
	}

	public String monthLabel(String ym) {
		if (ym == null || ym.length() < 7) {
			return ym == null ? "—" : ym;
		}
		return java.time.YearMonth.parse(ym).format(java.time.format.DateTimeFormatter.ofPattern("MMM yy", java.util.Locale.ENGLISH));
	}

	public String ordinal(Integer day) {
		int n = day == null ? 0 : day;
		if (n <= 0) {
			return "";
		}
		int v = n % 100;
		String suffix = (v >= 11 && v <= 13) ? "th" : switch (n % 10) {
			case 1 -> "st";
			case 2 -> "nd";
			case 3 -> "rd";
			default -> "th";
		};
		return n + suffix;
	}
}
