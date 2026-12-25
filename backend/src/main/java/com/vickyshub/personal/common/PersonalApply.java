package com.vickyshub.personal.common;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.vickyshub.exception.ApiException;
import com.vickyshub.personal.budget.Budget;
import com.vickyshub.personal.budget.BudgetDto;
import com.vickyshub.personal.calc.PersonalCalc;
import com.vickyshub.personal.card.CcPayment;
import com.vickyshub.personal.card.CcPaymentDto;
import com.vickyshub.personal.card.CreditCard;
import com.vickyshub.personal.card.CreditCardDto;
import com.vickyshub.personal.document.PersonalDocument;
import com.vickyshub.personal.document.PersonalFileDto;
import com.vickyshub.personal.due.Due;
import com.vickyshub.personal.due.DueDto;
import com.vickyshub.personal.expense.Expense;
import com.vickyshub.personal.expense.ExpenseDto;
import com.vickyshub.personal.purchase.Purchase;
import com.vickyshub.personal.purchase.PurchaseDto;
import com.vickyshub.personal.reminder.Reminder;
import com.vickyshub.personal.reminder.ReminderDto;
import com.vickyshub.personal.rental.RentPayment;
import com.vickyshub.personal.rental.RentPaymentDto;
import com.vickyshub.personal.rental.Rental;
import com.vickyshub.personal.rental.RentalDto;
import com.vickyshub.personal.subscription.Subscription;
import com.vickyshub.personal.subscription.SubscriptionDto;
import com.vickyshub.personal.subscription.SubscriptionFamily;
import com.vickyshub.personal.subscription.SubscriptionRenewal;
import com.vickyshub.personal.subscription.SubscriptionRenewalDto;
import com.vickyshub.personal.tax.TaxDto;
import com.vickyshub.personal.tax.TaxFamily;
import com.vickyshub.personal.tax.TaxPayment;
import com.vickyshub.personal.todo.Todo;
import com.vickyshub.personal.todo.TodoDto;
import com.vickyshub.personal.utility.UtilityBill;
import com.vickyshub.personal.utility.UtilityDto;
import com.vickyshub.personal.utility.UtilityFamily;

@Component
public class PersonalApply {

	private final PersonalStore store;
	private final PersonalMapper mapper;
	private final PersonalCalc calc;

	public PersonalApply(PersonalStore store, PersonalMapper mapper, PersonalCalc calc) {
		this.store = store;
		this.mapper = mapper;
		this.calc = calc;
	}

	public void due(Due row, DueDto dto) {
		row.setTitle(mapper.or(dto == null ? null : dto.title(), "Due"));
		row.setPerson(mapper.blank(dto == null ? null : dto.person()));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setDirection(mapper.or(dto == null ? null : dto.direction(), "i_owe"));
		row.setDueDate(mapper.date(dto == null ? null : dto.dueDate()));
		row.setStatus(mapper.or(dto == null ? null : dto.status(), "open"));
		row.setPaidOn(mapper.date(dto == null ? null : dto.paidOn()));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	public void tax(TaxPayment row, TaxDto dto, Long userId) {
		String type = mapper.or(dto == null ? null : dto.type(), "Other");
		String familyCode = mapper.or(dto == null ? null : dto.familyId(), row.getCode());
		TaxFamily family = store.taxFamilies.findByUserIdAndCode(userId, familyCode).orElseGet(() -> {
			TaxFamily created = new TaxFamily();
			created.setUserId(userId);
			created.setCode(familyCode);
			created.setTaxType(type);
			created.setAccount(mapper.or(dto == null ? null : dto.account(), ""));
			return store.taxFamilies.save(created);
		});
		Integer fyStart = dto == null || dto.fyStart() == null
				? calc.indianFyStartYear(mapper.date(dto == null ? null : dto.paidOn()))
				: dto.fyStart();
		String half = calc.halfYearTax(type) ? mapper.or(dto == null ? null : dto.half(), "") : "";
		row.setFamilyId(family.getId());
		row.setTitle(mapper.blank(dto == null ? null : dto.title()));
		row.setTaxType(type);
		row.setAccount(mapper.blank(dto == null ? null : dto.account()));
		row.setFyStart(fyStart);
		row.setHalf(half);
		String period = dto == null ? null : dto.period();
		row.setPeriodLabel(period == null || period.isBlank() ? calc.taxPeriodLabel(fyStart, half, type) : period);
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setPaidOn(mapper.date(dto == null ? null : dto.paidOn()));
		row.setNextDue(mapper.date(dto == null ? null : dto.nextDue()));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	public void utility(UtilityBill row, UtilityDto dto, Long userId) {
		String familyCode = mapper.or(dto == null ? null : dto.familyId(), row.getCode());
		UtilityFamily family = store.utilityFamilies.findByUserIdAndCode(userId, familyCode).orElseGet(() -> {
			UtilityFamily created = new UtilityFamily();
			created.setUserId(userId);
			created.setCode(familyCode);
			created.setName(mapper.or(dto == null ? null : dto.name(), "Utility bill"));
			created.setUtilityType(mapper.blank(dto == null ? null : dto.type()));
			created.setAccount(mapper.blank(dto == null ? null : dto.account()));
			return store.utilityFamilies.save(created);
		});
		String cycle = mapper.or(dto == null ? null : dto.cycle(), "prepaid");
		int days = dto == null || dto.validityDays() == null ? 0 : dto.validityDays();
		if (days <= 0 && "prepaid30".equals(cycle)) {
			days = 30;
		}
		LocalDate start = mapper.date(mapper.or(dto == null ? null : dto.startDate(), dto == null ? null : dto.lastPaid()));
		LocalDate next = mapper.date(dto == null ? null : dto.nextDue());
		if (next == null) {
			next = calc.nextFromCycle(start, cycle, days);
		}
		row.setFamilyId(family.getId());
		row.setName(mapper.or(dto == null ? null : dto.name(), "Utility bill"));
		row.setUtilityType(mapper.blank(dto == null ? null : dto.type()));
		row.setAccount(mapper.blank(dto == null ? null : dto.account()));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setCycle(cycle);
		row.setValidityDays(days);
		row.setStartDate(start);
		row.setLastPaid(mapper.date(mapper.or(dto == null ? null : dto.lastPaid(), dto == null ? null : dto.startDate())));
		row.setNextDue(next);
		row.setStatus(mapper.or(dto == null ? null : dto.status(), "active"));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	public void subscription(Subscription row, SubscriptionDto dto, Long userId) {
		String familyCode = mapper.or(dto == null ? null : dto.familyId(), row.getCode());
		SubscriptionFamily family = store.subscriptionFamilies.findByUserIdAndCode(userId, familyCode).orElseGet(() -> {
			SubscriptionFamily created = new SubscriptionFamily();
			created.setUserId(userId);
			created.setCode(familyCode);
			created.setName(mapper.or(dto == null ? null : dto.name(), "Subscription"));
			created.setCategory(mapper.or(dto == null ? null : dto.category(), "Entertainment"));
			return store.subscriptionFamilies.save(created);
		});
		String cycle = mapper.or(dto == null ? null : dto.cycle(), "monthly");
		LocalDate start = mapper.date(mapper.or(dto == null ? null : dto.startDate(), dto == null ? null : dto.lastPaid()));
		LocalDate next = mapper.date(dto == null ? null : dto.nextDue());
		if (next == null) {
			next = calc.nextFromCycle(start, cycle, 0);
		}
		row.setFamilyId(family.getId());
		row.setName(mapper.or(dto == null ? null : dto.name(), "Subscription"));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setCycle(cycle);
		row.setStartDate(start);
		row.setLastPaid(mapper.date(mapper.or(dto == null ? null : dto.lastPaid(), dto == null ? null : dto.startDate())));
		row.setNextDue(calc.oneTime(cycle) ? null : next);
		row.setCategory(mapper.or(dto == null ? null : dto.category(), "Entertainment"));
		row.setStatus(mapper.or(dto == null ? null : dto.status(), "active"));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	public void renewal(SubscriptionRenewal row, SubscriptionRenewalDto dto, Long userId) {
		String familyCode = mapper.or(dto == null ? null : dto.familyId(), dto == null ? null : dto.subId());
		if (familyCode == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Subscription renewal is missing a family");
		}
		SubscriptionFamily family = store.subscriptionFamilies.findByUserIdAndCode(userId, familyCode).orElseGet(() -> {
			SubscriptionFamily created = new SubscriptionFamily();
			created.setUserId(userId);
			created.setCode(familyCode);
			created.setName("Subscription");
			created.setCategory("Entertainment");
			return store.subscriptionFamilies.save(created);
		});
		row.setFamilyId(family.getId());
		row.setSubscriptionCode(mapper.blank(dto.subId()));
		row.setAmount(mapper.money(dto.amount()));
		row.setCycle(mapper.blank(dto.cycle()));
		row.setStartDate(mapper.date(dto.startDate()));
		row.setLastPaid(mapper.date(dto.lastPaid()));
		row.setNextDue(mapper.date(dto.nextDue()));
		row.setLoggedOn(mapper.date(dto.loggedOn()));
	}

	public void expense(Expense row, ExpenseDto dto) {
		row.setTitle(mapper.or(dto.title(), "Expense"));
		row.setAmount(mapper.money(dto.amount()));
		row.setExpenseDate(mapper.date(dto.date()));
		row.setCategory(mapper.or(dto.category(), "Other"));
		row.setSubcategory(mapper.blank(dto.subcategory()));
		row.setPaymentMode(mapper.blank(dto.paymentMode()));
		row.setNotes(mapper.blank(dto.notes()));
		row.setSourceId(mapper.blank(dto.sourceId()));
	}

	public void purchase(Purchase row, PurchaseDto dto) {
		LocalDate day = mapper.date(dto == null ? null : dto.date());
		BigDecimal years = dto == null ? null : dto.warrantyYears();
		LocalDate until = mapper.date(dto == null ? null : dto.warrantyUntil());
		if (until == null) {
			until = calc.addYears(day, years);
		}
		row.setTitle(mapper.or(dto == null ? null : dto.title(), "Purchase"));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setPurchaseDate(day);
		row.setVendor(mapper.blank(dto == null ? null : dto.vendor()));
		row.setWarrantyYears(years);
		row.setWarrantyUntil(until);
		row.setReturnStatus(mapper.or(dto == null ? null : dto.returnStatus(), "kept"));
		row.setReturnDate(mapper.date(dto == null ? null : dto.returnDate()));
		row.setRefundAmount(mapper.money(dto == null ? null : dto.refundAmount()));
		row.setRefundDate(mapper.date(dto == null ? null : dto.refundDate()));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	public void file(PersonalDocument row, PersonalFileDto dto) {
		row.setDocType(mapper.or(dto == null ? null : dto.type(), "Other"));
		row.setName(mapper.or(dto == null ? null : dto.name(), row.getDocType()));
		row.setNumber(mapper.blank(dto == null ? null : dto.number()));
		row.setProvider(mapper.blank(dto == null ? null : dto.provider()));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setIssueDate(mapper.date(dto == null ? null : dto.issueDate()));
		row.setExpiryDate(mapper.date(dto == null ? null : dto.expiryDate()));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	public void rental(Rental row, RentalDto dto) {
		LocalDate start = mapper.date(dto == null ? null : dto.agreementStart());
		Integer months = dto == null ? null : dto.agreementMonths();
		LocalDate end = mapper.date(dto == null ? null : dto.agreementEnd());
		if (end == null && start != null && months != null && months > 0) {
			end = calc.addMonths(start, months);
		}
		BigDecimal rent = dto != null && dto.rentAmount() != null ? dto.rentAmount() : mapper.money(dto == null ? null : dto.amount());
		BigDecimal amount = dto != null && dto.amount() != null ? dto.amount() : rent;
		row.setTitle(mapper.or(dto == null ? null : dto.title(), "Rental"));
		row.setTenant(mapper.blank(dto == null ? null : dto.tenant()));
		row.setPhone(mapper.blank(dto == null ? null : dto.phone()));
		row.setRentAmount(rent);
		row.setAmount(amount);
		row.setRentTiming(mapper.or(dto == null ? null : dto.rentTiming(), "upfront"));
		row.setDueDay(mapper.day(dto == null ? null : dto.dueDay(), 1));
		row.setAgreementStart(start);
		row.setAgreementMonths(months);
		row.setAgreementEnd(end);
		row.setStatus(mapper.or(dto == null ? null : dto.status(), "active"));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	public void rentPayment(RentPayment row, RentPaymentDto dto, Long userId) {
		Rental rental = store.rentals.findByUserIdAndCode(userId, dto == null ? null : dto.rentalId())
				.orElseThrow(() -> store.missing("Rental"));
		row.setRentalId(rental.getId());
		row.setMonthKey(mapper.or(dto.month(), calc.currentMonth()));
		row.setAmount(mapper.money(dto.amount()));
		row.setPaidOn(mapper.date(dto.paidOn()));
	}

	public void card(CreditCard row, CreditCardDto dto) {
		row.setName(mapper.or(dto == null ? null : dto.name(), "Credit card"));
		row.setBillingStartDay(mapper.day(dto == null ? null : dto.billingStartDay(), 1));
		row.setBillingEndDay(mapper.day(dto == null ? null : dto.billingEndDay(), 1));
		row.setStatementDay(mapper.day(dto == null ? null : dto.statementDay(), 18));
		int grace = dto == null || dto.gracePeriodDays() == null ? 18 : dto.gracePeriodDays();
		row.setGracePeriodDays(grace > 0 ? grace : 18);
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	public void ccPayment(CcPayment row, CcPaymentDto dto, Long userId) {
		CreditCard card = store.cards.findByUserIdAndCode(userId, dto == null ? null : dto.cardId())
				.orElseThrow(() -> store.missing("Credit card"));
		row.setCardId(card.getId());
		row.setPeriodKey(mapper.or(dto.periodKey(), calc.currentMonth()));
		row.setPaidOn(mapper.date(dto.paidOn()));
		row.setNoDue(Boolean.TRUE.equals(dto.noDue()));
	}

	public void budget(Budget row, BudgetDto dto) {
		row.setMonthKey(mapper.or(dto == null ? null : dto.month(), calc.currentMonth()));
		row.setCategory(mapper.or(dto == null ? null : dto.category(), "Other"));
		row.setPlanned(mapper.money(dto == null ? null : dto.planned()));
	}

	public void reminder(Reminder row, ReminderDto dto) {
		row.setTitle(mapper.or(dto == null ? null : dto.title(), "Reminder"));
		row.setDueDate(mapper.date(dto == null ? null : dto.dueDate()));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
		row.setDone(dto != null && Boolean.TRUE.equals(dto.done()));
	}

	public void todo(Todo row, TodoDto dto) {
		row.setTitle(mapper.or(dto == null ? null : dto.title(), "Todo"));
		row.setKind(mapper.or(dto == null ? null : dto.kind(), "todo"));
		row.setDueDate(mapper.date(dto == null ? null : dto.dueDate()));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
		row.setDone(dto != null && Boolean.TRUE.equals(dto.done()));
	}
}
