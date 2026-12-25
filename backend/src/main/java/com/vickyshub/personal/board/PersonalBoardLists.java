package com.vickyshub.personal.board;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.vickyshub.personal.calc.PersonalCalc;
import com.vickyshub.personal.calc.PersonalCardCalc;
import com.vickyshub.personal.calc.PersonalStatus;
import com.vickyshub.personal.calc.PersonalStatusCalc;
import com.vickyshub.personal.card.CcPaymentDto;
import com.vickyshub.personal.card.CreditCardDto;
import com.vickyshub.personal.document.PersonalDocumentDto;
import com.vickyshub.personal.document.PersonalFileDto;
import com.vickyshub.personal.due.DueDto;
import com.vickyshub.personal.expense.ExpenseDto;
import com.vickyshub.personal.purchase.PurchaseDto;
import com.vickyshub.personal.reminder.ReminderDto;
import com.vickyshub.personal.rental.RentalDto;
import com.vickyshub.personal.subscription.SubscriptionDto;
import com.vickyshub.personal.tax.TaxDto;
import com.vickyshub.personal.utility.UtilityDto;

@Component
public class PersonalBoardLists {

	private final PersonalCalc calc;
	private final PersonalStatusCalc status;
	private final PersonalCardCalc cards;

	public PersonalBoardLists(PersonalCalc calc, PersonalStatusCalc status, PersonalCardCalc cards) {
		this.calc = calc;
		this.status = status;
		this.cards = cards;
	}

	public List<DueBoardRow> dues(PersonalDocumentDto doc) {
		return list(doc.dues()).stream()
				.sorted(Comparator.comparing(row -> nvl(row.dueDate(), "9999")))
				.map(this::dueRow)
				.toList();
	}

	public List<TaxBoardRow> taxes(PersonalDocumentDto doc) {
		return list(doc.taxes()).stream()
				.filter(row -> Boolean.TRUE.equals(row.current()))
				.sorted(Comparator.comparing((TaxDto row) -> nvl(row.paidOn())).reversed())
				.map(row -> taxRow(doc, row))
				.toList();
	}

	public List<UtilityBoardRow> utilities(PersonalDocumentDto doc) {
		return list(doc.utilities()).stream()
				.sorted(Comparator
						.comparing((UtilityDto row) -> calc.currentUtil(row) ? 0 : 1)
						.thenComparing(row -> "upcoming".equals(row.role()) ? 1 : 0)
						.thenComparing((UtilityDto row) -> nvl(startOf(row)), Comparator.reverseOrder()))
				.map(row -> utilityRow(doc, row))
				.toList();
	}

	public List<SubscriptionBoardRow> subscriptions(PersonalDocumentDto doc) {
		return list(doc.subscriptions()).stream()
				.sorted(Comparator
						.comparing((SubscriptionDto row) -> calc.currentSub(row) ? 0 : 1)
						.thenComparing((SubscriptionDto row) -> nvl(row.startDate(), row.lastPaid()), Comparator.reverseOrder()))
				.map(row -> subRow(doc, row))
				.toList();
	}

	public List<PurchaseBoardRow> purchases(PersonalDocumentDto doc) {
		return list(doc.purchases()).stream()
				.sorted(Comparator.comparing((PurchaseDto row) -> nvl(row.date())).reversed())
				.map(row -> purchaseRow(doc, row))
				.toList();
	}

	public List<FileBoardRow> documents(PersonalDocumentDto doc) {
		return list(doc.documents()).stream().map(row -> fileRow(doc, row)).toList();
	}

	public List<RentalBoardRow> rentals(PersonalDocumentDto doc) {
		return list(doc.rentals()).stream()
				.sorted(Comparator
						.comparing((RentalDto row) -> "vacant".equals(row.status()) ? 1 : 0)
						.thenComparing(row -> nvl(row.agreementEnd(), "9999")))
				.map(row -> rentalRow(doc, row))
				.toList();
	}

	public List<CardBoardRow> cards(PersonalDocumentDto doc) {
		return list(doc.creditCards()).stream().map(row -> cardRow(doc, row)).toList();
	}

	public List<ReminderBoardRow> reminders(PersonalDocumentDto doc) {
		return list(doc.reminders()).stream()
				.sorted(Comparator.comparing(row -> nvl(row.dueDate(), "9999")))
				.map(row -> new ReminderBoardRow(row, status.dueLabel(row.dueDate()), calc.daysUntil(row.dueDate())))
				.toList();
	}

	DueBoardRow dueRow(DueDto due) {
		boolean paid = "paid".equals(due.status());
		Integer days = calc.daysUntil(due.dueDate());
		String pill = paid ? "pill-ok" : (days != null && days < 0 ? "pill-low" : "pill-warn");
		return new DueBoardRow(due, days, pill, paid ? "Settled" : "Open");
	}

	TaxBoardRow taxRow(PersonalDocumentDto doc, TaxDto tax) {
		Integer days = calc.daysUntil(tax.nextDue());
		boolean arrived = tax.nextDue() == null || tax.nextDue().isBlank() || (days != null && days <= 0);
		ExpenseDto expense = expenseBySource(doc, "tax:" + tax.id());
		return new TaxBoardRow(tax, calc.taxPeriodLabel(tax.fyStart(), tax.half(), tax.type()), arrived,
				expense != null, expense == null ? "" : expense.id());
	}

	UtilityBoardRow utilityRow(PersonalDocumentDto doc, UtilityDto util) {
		ExpenseDto expense = expenseByPrefix(doc, "utility:" + util.id());
		return new UtilityBoardRow(util, status.utilPayStatus(util), calc.currentUtil(util),
				status.alreadyRenewed(util, list(doc.utilities())), expense != null,
				expense == null ? "" : expense.id(), startOf(util));
	}

	SubscriptionBoardRow subRow(PersonalDocumentDto doc, SubscriptionDto sub) {
		ExpenseDto expense = expenseByPrefix(doc, "subscription:" + sub.id());
		return new SubscriptionBoardRow(sub, status.subStatus(sub), calc.currentSub(sub), calc.oneTime(sub.cycle()),
				expense != null, expense == null ? "" : expense.id());
	}

	PurchaseBoardRow purchaseRow(PersonalDocumentDto doc, PurchaseDto purchase) {
		ExpenseDto expense = expenseBySource(doc, "purchase:" + purchase.id());
		return new PurchaseBoardRow(purchase, status.warrantyStatus(purchase), status.purchaseReturnStatus(purchase),
				expense != null, expense == null ? "" : expense.id());
	}

	FileBoardRow fileRow(PersonalDocumentDto doc, PersonalFileDto file) {
		ExpenseDto expense = expenseBySource(doc, "document:" + file.id());
		return new FileBoardRow(file, status.docStatus(file), expense != null, expense == null ? "" : expense.id());
	}

	RentalBoardRow rentalRow(PersonalDocumentDto doc, RentalDto rental) {
		PersonalStatus agreement = status.agreementStatus(rental);
		String timing = nvl(rental.rentTiming(), "upfront");
		String month = nvl(rental.targetMonth(), calc.rentTargetMonth(timing));
		boolean vacant = "vacant".equals(rental.status());
		boolean paid = vacant || list(doc.rentPayments()).stream()
				.anyMatch(pay -> rental.id().equals(pay.rentalId()) && month.equals(pay.month()));
		String monthLbl = cards.monthLabel(month);
		String label = vacant ? "—" : paid ? "Received · " + monthLbl
				: "after".equals(timing) ? "Pending · " + monthLbl + " (paid after month)"
				: "Pending · " + monthLbl + " (upfront)";
		String pill = vacant ? "pill-muted" : paid ? "pill-ok" : "pill-warn";
		return new RentalBoardRow(rental, agreement, paid, label, pill, month,
				"after".equals(timing) ? "After month" : "Upfront", cards.ordinal(rental.dueDay() == null ? 1 : rental.dueDay()));
	}

	CardBoardRow cardRow(PersonalDocumentDto doc, CreditCardDto card) {
		var cycle = card.openCycle();
		CcPaymentDto payment = cycle == null ? null : list(doc.ccPayments()).stream()
				.filter(pay -> card.id().equals(pay.cardId()) && cycle.periodKey().equals(pay.periodKey()))
				.findFirst().orElse(null);
		boolean paid = payment != null || Boolean.TRUE.equals(card.cyclePaid());
		Integer stmtDays = cycle == null ? null : calc.daysUntil(cycle.statementDate());
		Integer dueDays = cycle == null ? null : calc.daysUntil(cycle.dueDate());
		boolean generated = stmtDays != null && stmtDays <= 0;
		String pill;
		String label;
		if (paid) {
			boolean noDue = payment != null && Boolean.TRUE.equals(payment.noDue());
			pill = noDue ? "pill-muted" : "pill-ok";
			label = (noDue ? "No dues · " : "Paid · ") + cards.monthLabel(cycle == null ? "" : cycle.periodKey());
		}
		else if (dueDays != null && dueDays < 0) {
			pill = "pill-low";
			label = "Overdue";
		}
		else if (dueDays != null && dueDays <= 7) {
			pill = "pill-warn";
			label = "Due in " + dueDays + "d";
		}
		else {
			pill = "pill-info";
			label = "Due " + status.formatDate(cycle == null ? "" : cycle.dueDate());
		}
		boolean reviewed = cycle != null && list(doc.ccStmtReviews()).stream()
				.anyMatch(row -> card.id().equals(row.cardId()) && cycle.periodKey().equals(row.periodKey()));
		String billing = cycle == null ? "—" : cards.billingLabel(cycle.billingStart(), cycle.billingEnd());
		return new CardBoardRow(card, billing, generated, stmtDays, dueDays, pill, label, payment, reviewed);
	}

	ExpenseDto expenseBySource(PersonalDocumentDto doc, String sourceId) {
		return list(doc.expenses()).stream().filter(row -> sourceId.equals(row.sourceId())).findFirst().orElse(null);
	}

	ExpenseDto expenseByPrefix(PersonalDocumentDto doc, String prefix) {
		return list(doc.expenses()).stream().filter(row -> {
			String sid = nvl(row.sourceId());
			return sid.equals(prefix) || sid.startsWith(prefix + ":");
		}).findFirst().orElse(null);
	}

	String startOf(UtilityDto util) {
		return nvl(util.startDate(), util.lastPaid());
	}

	<T> List<T> list(List<T> value) {
		return value == null ? List.of() : value;
	}

	String nvl(String value) {
		return value == null ? "" : value;
	}

	String nvl(String value, String fallback) {
		return value == null || value.isBlank() ? (fallback == null ? "" : fallback) : value;
	}
}
