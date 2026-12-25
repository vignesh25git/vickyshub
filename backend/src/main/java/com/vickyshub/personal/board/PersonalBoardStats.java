package com.vickyshub.personal.board;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.vickyshub.personal.calc.PersonalCalc;
import com.vickyshub.personal.calc.PersonalStatusCalc;
import com.vickyshub.personal.dashboard.GraphCategoryDto;
import com.vickyshub.personal.document.PersonalDocumentDto;
import com.vickyshub.personal.expense.ExpenseDto;
import com.vickyshub.personal.rental.RentalDto;
import com.vickyshub.personal.tax.TaxDto;
import com.vickyshub.personal.utility.UtilityDto;

@Component
public class PersonalBoardStats {

	private final PersonalCalc calc;
	private final PersonalStatusCalc status;
	private final PersonalBoardLists lists;

	public PersonalBoardStats(PersonalCalc calc, PersonalStatusCalc status, PersonalBoardLists lists) {
		this.calc = calc;
		this.status = status;
		this.lists = lists;
	}

	public TaxBoardStats tax(PersonalDocumentDto doc) {
		List<TaxDto> taxes = list(doc.taxes());
		BigDecimal total = taxes.stream().map(row -> money(row.amount())).reduce(BigDecimal.ZERO, BigDecimal::add);
		TaxDto next = taxes.stream().filter(row -> Boolean.TRUE.equals(row.current()) && notBlank(row.nextDue()))
				.min(Comparator.comparing(TaxDto::nextDue)).orElse(null);
		TaxDto last = taxes.stream().max(Comparator.comparing(row -> nvl(row.paidOn()))).orElse(null);
		return new TaxBoardStats(total, taxes.size(),
				next == null ? "" : next.nextDue(),
				next == null ? "" : nvl(next.title(), next.type()),
				last == null ? "" : nvl(last.paidOn()),
				last == null ? BigDecimal.ZERO : money(last.amount()));
	}

	public UtilityBoardStats utilities(PersonalDocumentDto doc) {
		List<UtilityDto> active = list(doc.utilities()).stream().filter(calc::currentUtil).toList();
		double estimate = active.stream().mapToDouble(calc::monthlyUtilAmount).sum();
		UtilityDto next = active.stream().filter(row -> notBlank(row.nextDue()))
				.min(Comparator.comparing(UtilityDto::nextDue)).orElse(null);
		int soon = (int) active.stream().filter(row -> calc.within(row.nextDue(), 7)).count();
		return new UtilityBoardStats(active.size(), BigDecimal.valueOf(Math.round(estimate)),
				next == null ? "" : next.nextDue(),
				next == null ? "" : next.name(),
				next == null ? BigDecimal.ZERO : money(next.amount()),
				soon);
	}

	public RentalBoardStats rentals(PersonalDocumentDto doc, List<RentalBoardRow> rows) {
		List<RentalDto> all = list(doc.rentals());
		int rented = (int) all.stream().filter(row -> !"vacant".equals(row.status())).count();
		int collected = (int) rows.stream().filter(row -> !"vacant".equals(row.rental().status()) && row.rentPaid()).count();
		RentalDto next = all.stream().filter(row -> notBlank(row.agreementEnd()))
				.min(Comparator.comparing(RentalDto::agreementEnd)).orElse(null);
		var agreement = next == null ? null : status.agreementStatus(next);
		boolean soon = agreement != null && agreement.days() != null && agreement.days() <= 30;
		return new RentalBoardStats(rented, all.size() - rented, collected,
				next == null ? "" : next.agreementEnd(),
				next == null ? "" : next.title(),
				agreement == null ? "" : agreement.label(),
				soon);
	}

	public CardBoardStats cards(PersonalDocumentDto doc, List<CardBoardRow> rows) {
		int unpaid = (int) rows.stream().filter(row -> row.payment() == null && !Boolean.TRUE.equals(row.card().cyclePaid())).count();
		int soon = (int) rows.stream().filter(row -> row.payment() == null && !Boolean.TRUE.equals(row.card().cyclePaid())
				&& row.dueDays() != null && row.dueDays() <= 7).count();
		return new CardBoardStats(rows.size(), unpaid, soon, list(doc.ccPayments()).size());
	}

	public ExpenseBoardDto expenses(PersonalDocumentDto doc, String month, String category, String subcategory, String mode) {
		String ym = month == null || month.isBlank() ? calc.currentMonth() : month;
		List<ExpenseDto> monthList = list(doc.expenses()).stream().filter(row -> ym.equals(calc.monthOf(row.date()))).toList();
		List<ExpenseDto> filtered = monthList.stream()
				.filter(row -> category == null || category.isBlank() || category.equals(nvl(row.category(), "Other")))
				.filter(row -> subcategory == null || subcategory.isBlank() || subcategory.equals(nvl(row.subcategory())))
				.filter(row -> mode == null || mode.isBlank() || mode.equals(modeOf(row)))
				.sorted(Comparator.comparing((ExpenseDto row) -> nvl(row.date())).reversed())
				.toList();
		BigDecimal total = filtered.stream().map(row -> money(row.amount())).reduce(BigDecimal.ZERO, BigDecimal::add);
		Map<String, BigDecimal> byCat = new LinkedHashMap<>();
		filtered.forEach(row -> {
			String key = nvl(row.category(), "Other");
			byCat.put(key, byCat.getOrDefault(key, BigDecimal.ZERO).add(money(row.amount())));
		});
		var topCat = byCat.entrySet().stream().max(Map.Entry.comparingByValue()).orElse(null);
		List<GraphCategoryDto> byMode = modes(monthList, doc);
		GraphCategoryDto topMode = byMode.stream().max(Comparator.comparing(GraphCategoryDto::value)).orElse(null);
		Set<String> cats = new LinkedHashSet<>();
		if (doc.settings() != null && doc.settings().categories() != null) {
			cats.addAll(doc.settings().categories());
		}
		list(doc.expenses()).forEach(row -> {
			if (notBlank(row.category())) {
				cats.add(row.category());
			}
		});
		List<String> subSource = (category == null || category.isBlank() ? monthList
				: monthList.stream().filter(row -> category.equals(row.category())).toList())
				.stream().map(ExpenseDto::subcategory).filter(this::notBlank).distinct().sorted().toList();
		Set<String> modeSet = new LinkedHashSet<>();
		if (doc.settings() != null && doc.settings().paymentModes() != null) {
			modeSet.addAll(doc.settings().paymentModes());
		}
		monthList.forEach(row -> modeSet.add(modeOf(row)));
		return new ExpenseBoardDto(ym, filtered, total, filtered.size(),
				topCat == null ? "" : topCat.getKey(),
				topCat == null ? BigDecimal.ZERO : topCat.getValue(),
				topMode == null ? "" : topMode.label(),
				topMode == null ? BigDecimal.ZERO : topMode.value(),
				byMode, new ArrayList<>(cats), subSource, new ArrayList<>(modeSet));
	}

	public List<GraphCategoryDto> modes(List<ExpenseDto> rows, PersonalDocumentDto doc) {
		Map<String, BigDecimal> by = new LinkedHashMap<>();
		rows.forEach(row -> {
			String key = modeOf(row);
			by.put(key, by.getOrDefault(key, BigDecimal.ZERO).add(money(row.amount())));
		});
		List<String> order = new ArrayList<>();
		if (doc.settings() != null && doc.settings().paymentModes() != null) {
			order.addAll(doc.settings().paymentModes());
		}
		order.add("Unspecified");
		return by.entrySet().stream()
				.sorted((a, b) -> {
					int ai = order.indexOf(a.getKey());
					int bi = order.indexOf(b.getKey());
					if (ai != -1 && bi != -1) {
						return Integer.compare(ai, bi);
					}
					if (ai != -1) {
						return -1;
					}
					if (bi != -1) {
						return 1;
					}
					return b.getValue().compareTo(a.getValue());
				})
				.map(entry -> new GraphCategoryDto(entry.getKey(), entry.getValue()))
				.toList();
	}

	String modeOf(ExpenseDto row) {
		return notBlank(row.paymentMode()) ? row.paymentMode() : "Unspecified";
	}

	BigDecimal money(BigDecimal value) {
		return value == null ? BigDecimal.ZERO : value;
	}

	<T> List<T> list(List<T> value) {
		return value == null ? List.of() : value;
	}

	boolean notBlank(String value) {
		return value != null && !value.isBlank();
	}

	String nvl(String value) {
		return value == null ? "" : value;
	}

	String nvl(String value, String fallback) {
		return value == null || value.isBlank() ? (fallback == null ? "" : fallback) : value;
	}
}
