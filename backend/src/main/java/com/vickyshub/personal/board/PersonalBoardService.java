package com.vickyshub.personal.board;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.vickyshub.personal.budget.BudgetViewDto;
import com.vickyshub.personal.calc.PersonalCalc;
import com.vickyshub.personal.calc.PersonalCardCalc;
import com.vickyshub.personal.calc.PersonalStatus;
import com.vickyshub.personal.calc.PersonalStatusCalc;
import com.vickyshub.personal.common.PersonalStore;
import com.vickyshub.personal.dashboard.PersonalDashboardDto;
import com.vickyshub.personal.dashboard.PersonalDashboardService;
import com.vickyshub.personal.dashboard.PersonalEventDto;
import com.vickyshub.personal.dashboard.PersonalGraphsDto;
import com.vickyshub.personal.document.PersonalDocumentDto;
import com.vickyshub.personal.expense.ExpenseDto;
import com.vickyshub.personal.reminder.ReminderDto;

@Service
public class PersonalBoardService {

	private final PersonalStore store;
	private final PersonalCalc calc;
	private final PersonalStatusCalc status;
	private final PersonalCardCalc cardsCalc;
	private final PersonalDashboardService dashboard;
	private final PersonalBoardLists lists;
	private final PersonalBoardStats stats;

	public PersonalBoardService(
			PersonalStore store,
			PersonalCalc calc,
			PersonalStatusCalc status,
			PersonalCardCalc cardsCalc,
			PersonalDashboardService dashboard,
			PersonalBoardLists lists,
			PersonalBoardStats stats) {
		this.store = store;
		this.calc = calc;
		this.status = status;
		this.cardsCalc = cardsCalc;
		this.dashboard = dashboard;
		this.lists = lists;
		this.stats = stats;
	}

	public PersonalBoardDto board(
			String username,
			String expenseMonth,
			String expenseCat,
			String expenseSub,
			String expenseMode,
			String budgetMonth,
			String graphMonth,
			String graphCat,
			Integer upcomingDays) {
		PersonalDocumentDto doc = store.document(username);
		PersonalDashboardDto dash = dashboard.dashboard(username);
		int window = upcomingDays == null || upcomingDays <= 0 ? 7 : upcomingDays;
		List<PersonalEventBoard> events = events(dash.upcoming());
		List<DueBoardRow> dues = lists.dues(doc);
		List<RentalBoardRow> rentals = lists.rentals(doc);
		List<CardBoardRow> cards = lists.cards(doc);
		String expMonth = blank(expenseMonth) ? calc.currentMonth() : expenseMonth;
		String budMonth = blank(budgetMonth) ? calc.currentMonth() : budgetMonth;
		String gMonth = blank(graphMonth) ? calc.currentMonth() : graphMonth;
		BudgetViewDto budget = dashboard.budget(username, budMonth);
		PersonalGraphsDto graphs = graphs(username, gMonth, graphCat, doc);
		return new PersonalBoardDto(
				calc.todayKey(),
				calc.currentMonth(),
				doc,
				dash,
				dash.badges(),
				events(dash.attention()),
				events.stream().filter(row -> row.days() != null && row.days() >= 0 && row.days() <= window).toList(),
				list(doc.reminders()).stream().filter(row -> !Boolean.TRUE.equals(row.done()))
						.sorted(Comparator.comparing(row -> nvl(row.dueDate(), "9999"))).limit(8).toList(),
				rentalAlerts(doc),
				statementAlerts(cards),
				cardAlerts(cards),
				dues,
				lists.taxes(doc),
				stats.tax(doc),
				lists.utilities(doc),
				stats.utilities(doc),
				lists.subscriptions(doc),
				stats.expenses(doc, expMonth, expenseCat, expenseSub, expenseMode),
				budget,
				graphs,
				lists.purchases(doc),
				lists.documents(doc),
				rentals,
				stats.rentals(doc, rentals),
				cards,
				stats.cards(doc, cards),
				lists.reminders(doc),
				list(doc.todos()),
				today(events));
	}

	PersonalGraphsDto graphs(String username, String month, String category, PersonalDocumentDto doc) {
		PersonalGraphsDto base = dashboard.graphs(username, month);
		List<ExpenseDto> monthList = list(doc.expenses()).stream()
				.filter(row -> base.month().equals(calc.monthOf(row.date())))
				.filter(row -> blank(category) || category.equals(nvl(row.category(), "Other")))
				.toList();
		return new PersonalGraphsDto(
				base.month(), base.monthTotal(), base.monthCount(), base.yearTotal(),
				base.monthly(), base.categories(), base.daily(), base.peakDay(), base.peakValue(),
				stats.modes(monthList, doc), base.yearAverage());
	}

	List<PersonalEventBoard> events(List<PersonalEventDto> source) {
		return list(source).stream()
				.map(row -> new PersonalEventBoard(row.date(), row.title(), row.sub(), row.kind(), row.renewed(),
						status.dueLabel(row.date()), calc.daysUntil(row.date())))
				.toList();
	}

	PersonalTodayDto today(List<PersonalEventBoard> events) {
		return new PersonalTodayDto(
				events.stream().filter(row -> row.days() != null && row.days() < 0 && !row.renewed()).toList(),
				events.stream().filter(row -> row.days() != null && row.days() == 0 && !row.renewed()).toList());
	}

	List<RentalAlertRow> rentalAlerts(PersonalDocumentDto doc) {
		List<RentalAlertRow> rows = new ArrayList<>();
		list(doc.rentals()).forEach(rental -> {
			PersonalStatus agreement = status.agreementStatus(rental);
			if (agreement == null || agreement.days() == null || agreement.days() > 30) {
				return;
			}
			String timing = nvl(rental.rentTiming(), "upfront");
			rows.add(new RentalAlertRow(rental.title(), nvl(rental.tenant()), rental.agreementEnd(), agreement.days(),
					"after".equals(timing) ? "After month" : "Upfront",
					cardsCalc.ordinal(rental.dueDay() == null ? 1 : rental.dueDay())));
		});
		rows.sort(Comparator.comparing(row -> row.days() == null ? 999 : row.days()));
		return rows;
	}

	List<CardAlertRow> statementAlerts(List<CardBoardRow> cards) {
		return cards.stream()
				.filter(row -> row.statementDays() != null && row.statementDays() <= -1)
				.filter(row -> row.payment() == null && !Boolean.TRUE.equals(row.card().cyclePaid()) && !row.reviewed())
				.sorted(Comparator.comparing((CardBoardRow row) -> row.statementDays() == null ? 0 : -row.statementDays()).reversed())
				.map(row -> new CardAlertRow(row.card().id(), row.card().name(),
						row.card().openCycle() == null ? "" : row.card().openCycle().periodKey(),
						row.card().openCycle() == null ? "" : row.card().openCycle().dueDate(),
						row.card().openCycle() == null ? "" : row.card().openCycle().statementDate(),
						row.dueDays(), row.statementDays() == null ? 0 : -row.statementDays()))
				.toList();
	}

	List<CardAlertRow> cardAlerts(List<CardBoardRow> cards) {
		return cards.stream()
				.filter(row -> row.payment() == null && !Boolean.TRUE.equals(row.card().cyclePaid()))
				.filter(row -> row.dueDays() != null && row.dueDays() <= 14)
				.sorted(Comparator.comparing(row -> row.dueDays() == null ? 999 : row.dueDays()))
				.map(row -> new CardAlertRow(row.card().id(), row.card().name(),
						row.card().openCycle() == null ? "" : row.card().openCycle().periodKey(),
						row.card().openCycle() == null ? "" : row.card().openCycle().dueDate(),
						row.card().openCycle() == null ? "" : row.card().openCycle().statementDate(),
						row.dueDays(), row.statementDays() == null ? 0 : -row.statementDays()))
				.toList();
	}

	<T> List<T> list(List<T> value) {
		return value == null ? List.of() : value;
	}

	boolean blank(String value) {
		return value == null || value.isBlank();
	}

	String nvl(String value) {
		return value == null ? "" : value;
	}

	String nvl(String value, String fallback) {
		return value == null || value.isBlank() ? (fallback == null ? "" : fallback) : value;
	}
}
