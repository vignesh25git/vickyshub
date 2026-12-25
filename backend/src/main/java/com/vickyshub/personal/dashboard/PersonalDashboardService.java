package com.vickyshub.personal.dashboard;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.vickyshub.personal.budget.BudgetRowDto;
import com.vickyshub.personal.budget.BudgetViewDto;
import com.vickyshub.personal.calc.PersonalCalc;
import com.vickyshub.personal.common.PersonalStore;
import com.vickyshub.personal.document.PersonalDocumentDto;
import com.vickyshub.personal.expense.ExpenseDto;
import com.vickyshub.personal.subscription.SubscriptionDto;
import com.vickyshub.personal.utility.UtilityDto;

@Service
public class PersonalDashboardService {

	private final PersonalStore store;
	private final PersonalCalc calc;

	public PersonalDashboardService(PersonalStore store, PersonalCalc calc) {
		this.store = store;
		this.calc = calc;
	}

	public PersonalDashboardDto dashboard(String username) {
		PersonalDocumentDto doc = store.document(username);
		List<PersonalEventDto> events = upcomingEvents(doc);
		List<PersonalEventDto> overdue = events.stream().filter(e -> {
			Integer days = calc.daysUntil(e.date());
			return days != null && days < 0 && !e.renewed();
		}).toList();
		List<PersonalEventDto> soon = events.stream().filter(e -> {
			Integer days = calc.daysUntil(e.date());
			return days != null && days <= 7 && !e.renewed();
		}).toList();
		List<PersonalEventDto> attention = events.stream().filter(e -> {
			Integer days = calc.daysUntil(e.date());
			return days != null && days <= 2 && !e.renewed();
		}).toList();
		String month = calc.currentMonth();
		List<ExpenseDto> monthExpenses = list(doc.expenses()).stream()
				.filter(e -> month.equals(calc.monthOf(e.date())))
				.toList();
		BigDecimal monthSpend = monthExpenses.stream().map(e -> store.mapper().money(e.amount())).reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal iOwe = list(doc.dues()).stream()
				.filter(d -> !"paid".equals(d.status()) && !"owed_to_me".equals(d.direction()))
				.map(d -> store.mapper().money(d.amount()))
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal owedMe = list(doc.dues()).stream()
				.filter(d -> !"paid".equals(d.status()) && "owed_to_me".equals(d.direction()))
				.map(d -> store.mapper().money(d.amount()))
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		List<SubscriptionDto> activeSubs = list(doc.subscriptions()).stream().filter(calc::currentSub).toList();
		double subMonthly = activeSubs.stream()
				.mapToDouble(s -> calc.monthlySubAmount(s.cycle(), store.mapper().money(s.amount())))
				.sum();
		List<UtilityDto> activeUtils = list(doc.utilities()).stream().filter(calc::currentUtil).toList();
		BudgetViewDto budget = budget(username, month);
		PersonalBadgesDto badges = new PersonalBadgesDto(
				list(doc.dues()).stream().filter(d -> !"paid".equals(d.status())).count(),
				list(doc.taxes()).stream().anyMatch(t -> Boolean.TRUE.equals(t.current()) && calc.within(t.nextDue(), 14)),
				activeSubs.stream().filter(s -> calc.within(s.nextDue(), 7)).count(),
				activeSubs.stream().anyMatch(s -> calc.overdueDate(s.nextDue())),
				activeUtils.stream().filter(u -> calc.within(u.nextDue(), 7)).count(),
				activeUtils.stream().anyMatch(u -> calc.overdueDate(u.nextDue())),
				list(doc.reminders()).stream().anyMatch(r -> !Boolean.TRUE.equals(r.done()) && calc.dueOrOverdue(r.dueDate())),
				list(doc.todos()).stream().filter(t -> !Boolean.TRUE.equals(t.done())).count(),
				list(doc.rentals()).stream().anyMatch(r -> {
					Integer days = calc.daysUntil(r.agreementEnd());
					return days != null && days <= 30;
				}),
				list(doc.creditCards()).stream().filter(c -> c.openCycle() != null && !Boolean.TRUE.equals(c.cyclePaid())
						&& calc.within(c.openCycle().dueDate(), 7)).count(),
				list(doc.creditCards()).stream().anyMatch(c -> c.openCycle() != null && !Boolean.TRUE.equals(c.cyclePaid())
						&& calc.overdueDate(c.openCycle().dueDate())),
				budget.over());
		return new PersonalDashboardDto(
				overdue.size(),
				soon.size(),
				iOwe,
				owedMe,
				monthSpend,
				monthExpenses.size(),
				Math.round(subMonthly),
				activeSubs.size(),
				attention.stream().limit(6).toList(),
				events,
				badges,
				isEmpty(doc));
	}

	public BudgetViewDto budget(String username, String month) {
		PersonalDocumentDto doc = store.document(username);
		String ym = month == null || month.isBlank() ? calc.currentMonth() : month;
		Set<String> cats = new LinkedHashSet<>();
		if (doc.settings() != null && doc.settings().categories() != null) {
			cats.addAll(doc.settings().categories());
		}
		list(doc.expenses()).stream().filter(e -> ym.equals(calc.monthOf(e.date())))
				.forEach(e -> cats.add(store.mapper().or(e.category(), "Other")));
		list(doc.budgets()).stream().filter(b -> ym.equals(b.month())).forEach(b -> cats.add(b.category()));
		List<BudgetRowDto> rows = new ArrayList<>();
		BigDecimal plannedTotal = BigDecimal.ZERO;
		BigDecimal actualTotal = BigDecimal.ZERO;
		int overCount = 0;
		for (String cat : cats.stream().sorted().toList()) {
			BigDecimal planned = list(doc.budgets()).stream()
					.filter(b -> ym.equals(b.month()) && cat.equals(b.category()))
					.map(b -> store.mapper().money(b.planned()))
					.findFirst()
					.orElse(BigDecimal.ZERO);
			BigDecimal actual = list(doc.expenses()).stream()
					.filter(e -> ym.equals(calc.monthOf(e.date())) && cat.equals(store.mapper().or(e.category(), "Other")))
					.map(e -> store.mapper().money(e.amount()))
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			plannedTotal = plannedTotal.add(planned);
			actualTotal = actualTotal.add(actual);
			boolean over = planned.compareTo(BigDecimal.ZERO) > 0 && actual.compareTo(planned) > 0;
			if (over) {
				overCount += 1;
			}
			int usedPct = planned.compareTo(BigDecimal.ZERO) > 0
					? actual.multiply(BigDecimal.valueOf(100)).divide(planned, 0, RoundingMode.HALF_UP).intValue()
					: 0;
			rows.add(new BudgetRowDto(cat, planned, actual, actual.subtract(planned), usedPct, over));
		}
		return new BudgetViewDto(ym, plannedTotal, actualTotal, overCount, overCount > 0, rows);
	}

	public PersonalGraphsDto graphs(String username, String month) {
		PersonalDocumentDto doc = store.document(username);
		String ym = month == null || month.isBlank() ? calc.currentMonth() : month;
		List<ExpenseDto> monthList = list(doc.expenses()).stream().filter(e -> ym.equals(calc.monthOf(e.date()))).toList();
		BigDecimal monthTotal = monthList.stream().map(e -> store.mapper().money(e.amount())).reduce(BigDecimal.ZERO, BigDecimal::add);
		List<GraphPointDto> monthly = new ArrayList<>();
		YearMonth cursor = YearMonth.parse(calc.currentMonth()).minusMonths(11);
		BigDecimal yearTotal = BigDecimal.ZERO;
		for (int i = 0; i < 12; i++) {
			String key = cursor.plusMonths(i).toString();
			BigDecimal value = list(doc.expenses()).stream()
					.filter(e -> key.equals(calc.monthOf(e.date())))
					.map(e -> store.mapper().money(e.amount()))
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			yearTotal = yearTotal.add(value);
			monthly.add(new GraphPointDto(key, value, key.equals(ym)));
		}
		Map<String, BigDecimal> byCat = new LinkedHashMap<>();
		monthList.forEach(e -> {
			String cat = store.mapper().or(e.category(), "Other");
			byCat.put(cat, byCat.getOrDefault(cat, BigDecimal.ZERO).add(store.mapper().money(e.amount())));
		});
		List<GraphCategoryDto> categoriesOut = byCat.entrySet().stream()
				.sorted((a, b) -> b.getValue().compareTo(a.getValue()))
				.map(entry -> new GraphCategoryDto(entry.getKey(), entry.getValue()))
				.toList();
		int days = YearMonth.parse(ym).lengthOfMonth();
		List<GraphDayDto> daily = new ArrayList<>();
		BigDecimal peak = BigDecimal.ZERO;
		int peakDay = 0;
		for (int day = 1; day <= days; day++) {
			String suffix = String.format("%02d", day);
			BigDecimal value = monthList.stream()
					.filter(e -> e.date() != null && e.date().length() >= 10 && e.date().substring(8, 10).equals(suffix))
					.map(e -> store.mapper().money(e.amount()))
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			if (value.compareTo(peak) > 0) {
				peak = value;
				peakDay = day;
			}
			daily.add(new GraphDayDto(day, value));
		}
		return new PersonalGraphsDto(ym, monthTotal, monthList.size(), yearTotal, monthly, categoriesOut, daily, peakDay, peak);
	}

	List<PersonalEventDto> upcomingEvents(PersonalDocumentDto doc) {
		List<PersonalEventDto> items = new ArrayList<>();
		list(doc.dues()).stream().filter(d -> !"paid".equals(d.status()) && notBlank(d.dueDate())).forEach(d -> items.add(event(
				d.dueDate(), d.title(),
				("owed_to_me".equals(d.direction()) ? "Owed to you" : "You owe") + " · " + d.amount(),
				"Due", false)));
		list(doc.taxes()).stream().filter(t -> Boolean.TRUE.equals(t.current()) && notBlank(t.nextDue())).forEach(t -> items.add(event(
				t.nextDue(), store.mapper().or(t.title(), t.type()),
				"Tax next due · last paid " + t.amount(), "Tax", false)));
		list(doc.subscriptions()).stream().filter(calc::currentSub).filter(s -> notBlank(s.nextDue())).forEach(s -> items.add(event(
				s.nextDue(), s.name(),
				"Subscription · " + s.amount() + " / " + store.mapper().or(s.cycle(), "monthly"), "Sub", false)));
		list(doc.utilities()).stream().filter(calc::currentUtil).filter(u -> notBlank(u.nextDue())).forEach(u -> {
			boolean renewed = list(doc.utilities()).stream().anyMatch(other ->
					store.mapper().nvl(u.familyId()).equals(store.mapper().nvl(other.familyId())) && "upcoming".equals(other.role()));
			items.add(event(u.nextDue(), u.name(), store.mapper().or(u.type(), "Utility") + " · " + u.amount(), "Utility", renewed));
		});
		list(doc.documents()).stream().filter(d -> notBlank(d.expiryDate())).forEach(d -> items.add(event(
				d.expiryDate(), store.mapper().or(d.name(), d.type()), d.type(), "Document", false)));
		list(doc.reminders()).stream().filter(r -> !Boolean.TRUE.equals(r.done()) && notBlank(r.dueDate())).forEach(r -> items.add(event(
				r.dueDate(), r.title(), store.mapper().or(r.notes(), "Reminder"), "Reminder", false)));
		list(doc.todos()).stream().filter(t -> !Boolean.TRUE.equals(t.done()) && notBlank(t.dueDate())).forEach(t -> items.add(event(
				t.dueDate(), t.title(),
				"buy".equals(t.kind()) ? "Buy list" : store.mapper().or(t.notes(), "Todo"),
				"buy".equals(t.kind()) ? "Buy" : "Todo", false)));
		list(doc.creditCards()).forEach(c -> {
			if (Boolean.TRUE.equals(c.cyclePaid()) || c.openCycle() == null) {
				return;
			}
			items.add(event(c.openCycle().dueDate(), c.name(), "Credit card · statement " + c.openCycle().statementDate(), "Card", false));
		});
		items.sort((a, b) -> store.mapper().nvl(a.date()).compareTo(store.mapper().nvl(b.date())));
		return items;
	}

	private PersonalEventDto event(String date, String title, String sub, String kind, boolean renewed) {
		return new PersonalEventDto(date == null ? "" : date, title == null ? "" : title, sub == null ? "" : sub, kind, renewed);
	}

	private boolean isEmpty(PersonalDocumentDto doc) {
		return list(doc.dues()).isEmpty() && list(doc.taxes()).isEmpty() && list(doc.utilities()).isEmpty()
				&& list(doc.subscriptions()).isEmpty() && list(doc.expenses()).isEmpty() && list(doc.purchases()).isEmpty()
				&& list(doc.rentals()).isEmpty() && list(doc.creditCards()).isEmpty() && list(doc.documents()).isEmpty()
				&& list(doc.budgets()).isEmpty() && list(doc.reminders()).isEmpty() && list(doc.todos()).isEmpty();
	}

	private <T> List<T> list(List<T> value) {
		return value == null ? List.of() : value;
	}

	private boolean notBlank(String value) {
		return value != null && !value.isBlank();
	}
}
