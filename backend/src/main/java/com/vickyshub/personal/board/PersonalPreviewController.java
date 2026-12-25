package com.vickyshub.personal.board;

import java.math.BigDecimal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.personal.calc.PersonalCalc;
import com.vickyshub.personal.calc.PersonalCardCalc;
import com.vickyshub.personal.calc.PersonalStatusCalc;

@RestController
@RequestMapping("/api/personal/preview")
public class PersonalPreviewController {

	private final PersonalCalc calc;
	private final PersonalCardCalc cards;
	private final PersonalStatusCalc status;

	public PersonalPreviewController(PersonalCalc calc, PersonalCardCalc cards, PersonalStatusCalc status) {
		this.calc = calc;
		this.cards = cards;
		this.status = status;
	}

	@GetMapping("/next-due")
	public PersonalPreviewDto nextDue(
			@RequestParam(required = false) String from,
			@RequestParam(required = false) String cycle,
			@RequestParam(required = false) Integer days) {
		var next = calc.nextFromCycle(calc.parseDate(from), cycle, days == null ? 0 : days);
		String value = calc.dateText(next);
		String hint = value.isBlank() ? "Pick a start date to set next due."
				: "Started " + status.formatDate(from) + " → next due " + status.formatDate(value);
		return new PersonalPreviewDto(value, hint);
	}

	@GetMapping("/warranty")
	public PersonalPreviewDto warranty(
			@RequestParam(required = false) String date,
			@RequestParam(required = false) BigDecimal years) {
		var until = calc.addYears(calc.parseDate(date), years);
		String value = calc.dateText(until);
		String hint = value.isBlank() ? "Enter warranty years to set the expiry date automatically."
				: "Purchase date + " + years + (years != null && years.compareTo(BigDecimal.ONE) == 0 ? " year" : " years")
						+ " → expires " + status.formatDate(value);
		return new PersonalPreviewDto(value, hint);
	}

	@GetMapping("/agreement")
	public PersonalPreviewDto agreement(
			@RequestParam(required = false) String start,
			@RequestParam(required = false) Integer months) {
		var end = start == null || months == null || months <= 0 ? null : calc.addMonths(calc.parseDate(start), months);
		String value = calc.dateText(end);
		String hint = value.isBlank() ? "Enter the duration in months to set the expiry date automatically."
				: "Signed " + status.formatDate(start) + " + " + months + " months → expires " + status.formatDate(value);
		return new PersonalPreviewDto(value, hint);
	}

	@GetMapping("/tax-half-end")
	public PersonalPreviewDto taxHalfEnd(
			@RequestParam(required = false) Integer fyStart,
			@RequestParam(required = false) String half) {
		return new PersonalPreviewDto(calc.taxHalfEnd(fyStart, half), "");
	}

	@GetMapping("/card")
	public PersonalPreviewDto card(
			@RequestParam(required = false) Integer statementDay,
			@RequestParam(required = false) Integer gracePeriodDays,
			@RequestParam(required = false) Integer billingStartDay,
			@RequestParam(required = false) Integer billingEndDay) {
		int stmtDay = statementDay == null ? 18 : statementDay;
		int grace = gracePeriodDays == null ? 18 : gracePeriodDays;
		int startDay = billingStartDay == null ? 1 : billingStartDay;
		int endDay = billingEndDay == null ? 1 : billingEndDay;
		var period = cards.billingPeriod(startDay, endDay, stmtDay, calc.currentMonth());
		var stmt = cards.dateFromDay(calc.currentMonth(), stmtDay);
		var due = stmt.plusDays(grace);
		String hint = cards.billingLabel(period.billingStart(), period.billingEnd())
				+ " · due " + status.formatDate(due.toString())
				+ " (statement " + status.formatDate(stmt.toString()) + " + " + grace + "d)";
		return new PersonalPreviewDto(due.toString(), hint);
	}

	@GetMapping("/fy")
	public PersonalPreviewDto fy() {
		return new PersonalPreviewDto(String.valueOf(calc.indianFyStartYear(null)), calc.currentTaxHalf());
	}
}
