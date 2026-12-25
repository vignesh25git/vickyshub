package com.vickyshub.personal.common;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.vickyshub.exception.ApiException;
import com.vickyshub.personal.budget.BudgetRepository;
import com.vickyshub.personal.calc.PersonalCalc;
import com.vickyshub.personal.calc.PersonalCardCalc;
import com.vickyshub.personal.card.CardCycleDto;
import com.vickyshub.personal.card.CcPaymentDto;
import com.vickyshub.personal.card.CcPaymentRepository;
import com.vickyshub.personal.card.CcStatementReviewRepository;
import com.vickyshub.personal.card.CreditCard;
import com.vickyshub.personal.card.CreditCardDto;
import com.vickyshub.personal.card.CreditCardRepository;
import com.vickyshub.personal.document.PersonalDocumentDto;
import com.vickyshub.personal.document.PersonalDocumentRepository;
import com.vickyshub.personal.due.DueRepository;
import com.vickyshub.personal.expense.ExpenseCategoryRepository;
import com.vickyshub.personal.expense.ExpenseRepository;
import com.vickyshub.personal.expense.ExpenseSubcategoryRepository;
import com.vickyshub.personal.expense.PaymentModeRepository;
import com.vickyshub.personal.purchase.PersonalPurchaseRepository;
import com.vickyshub.personal.reminder.ReminderRepository;
import com.vickyshub.personal.rental.RentPaymentRepository;
import com.vickyshub.personal.rental.Rental;
import com.vickyshub.personal.rental.RentalRepository;
import com.vickyshub.personal.setting.PersonalSettingRepository;
import com.vickyshub.personal.subscription.SubscriptionFamilyRepository;
import com.vickyshub.personal.subscription.SubscriptionRenewalRepository;
import com.vickyshub.personal.subscription.SubscriptionRepository;
import com.vickyshub.personal.tax.TaxDto;
import com.vickyshub.personal.tax.TaxFamilyRepository;
import com.vickyshub.personal.tax.TaxPaymentRepository;
import com.vickyshub.personal.todo.TodoRepository;
import com.vickyshub.personal.utility.UtilityBillRepository;
import com.vickyshub.personal.utility.UtilityDto;
import com.vickyshub.personal.utility.UtilityFamilyRepository;
import com.vickyshub.service.UserService;

import jakarta.persistence.EntityManager;

@Component
public class PersonalStore {

	private final UserService users;
	private final EntityManager entityManager;
	private final PersonalMapper mapper;
	private final PersonalCalc calc;
	private final PersonalCardCalc cardsCalc;
	public final PersonalSettingRepository settings;
	public final ExpenseCategoryRepository categories;
	public final ExpenseSubcategoryRepository subcategories;
	public final PaymentModeRepository paymentModes;
	public final DueRepository dues;
	public final TaxFamilyRepository taxFamilies;
	public final TaxPaymentRepository taxes;
	public final UtilityFamilyRepository utilityFamilies;
	public final UtilityBillRepository utilities;
	public final SubscriptionFamilyRepository subscriptionFamilies;
	public final SubscriptionRepository subscriptions;
	public final SubscriptionRenewalRepository subscriptionRenewals;
	public final ExpenseRepository expenses;
	public final PersonalPurchaseRepository purchases;
	public final PersonalDocumentRepository documents;
	public final RentalRepository rentals;
	public final RentPaymentRepository rentPayments;
	public final CreditCardRepository cards;
	public final CcPaymentRepository ccPayments;
	public final CcStatementReviewRepository ccReviews;
	public final BudgetRepository budgets;
	public final ReminderRepository reminders;
	public final TodoRepository todos;

	public PersonalStore(
			UserService users, EntityManager entityManager, PersonalMapper mapper, PersonalCalc calc, PersonalCardCalc cardsCalc,
			PersonalSettingRepository settings, ExpenseCategoryRepository categories, ExpenseSubcategoryRepository subcategories,
			PaymentModeRepository paymentModes, DueRepository dues, TaxFamilyRepository taxFamilies, TaxPaymentRepository taxes,
			UtilityFamilyRepository utilityFamilies, UtilityBillRepository utilities, SubscriptionFamilyRepository subscriptionFamilies,
			SubscriptionRepository subscriptions, SubscriptionRenewalRepository subscriptionRenewals, ExpenseRepository expenses,
			PersonalPurchaseRepository purchases, PersonalDocumentRepository documents, RentalRepository rentals,
			RentPaymentRepository rentPayments, CreditCardRepository cards, CcPaymentRepository ccPayments,
			CcStatementReviewRepository ccReviews, BudgetRepository budgets, ReminderRepository reminders, TodoRepository todos) {
		this.users = users;
		this.entityManager = entityManager;
		this.mapper = mapper;
		this.calc = calc;
		this.cardsCalc = cardsCalc;
		this.settings = settings;
		this.categories = categories;
		this.subcategories = subcategories;
		this.paymentModes = paymentModes;
		this.dues = dues;
		this.taxFamilies = taxFamilies;
		this.taxes = taxes;
		this.utilityFamilies = utilityFamilies;
		this.utilities = utilities;
		this.subscriptionFamilies = subscriptionFamilies;
		this.subscriptions = subscriptions;
		this.subscriptionRenewals = subscriptionRenewals;
		this.expenses = expenses;
		this.purchases = purchases;
		this.documents = documents;
		this.rentals = rentals;
		this.rentPayments = rentPayments;
		this.cards = cards;
		this.ccPayments = ccPayments;
		this.ccReviews = ccReviews;
		this.budgets = budgets;
		this.reminders = reminders;
		this.todos = todos;
	}

	public Long userId(String username) {
		return users.requireByUsername(username).getId();
	}

	public PersonalMapper mapper() {
		return mapper;
	}

	public PersonalCalc calc() {
		return calc;
	}

	public EntityManager entityManager() {
		return entityManager;
	}

	public ApiException missing(String label) {
		return new ApiException(HttpStatus.NOT_FOUND, label + " not found");
	}

	public boolean hasRows(Long userId) {
		return dues.countByUserId(userId) > 0 || taxes.countByUserId(userId) > 0 || utilities.countByUserId(userId) > 0
				|| subscriptions.countByUserId(userId) > 0 || expenses.countByUserId(userId) > 0 || purchases.countByUserId(userId) > 0
				|| rentals.countByUserId(userId) > 0 || cards.countByUserId(userId) > 0 || documents.countByUserId(userId) > 0
				|| budgets.countByUserId(userId) > 0 || reminders.countByUserId(userId) > 0 || todos.countByUserId(userId) > 0
				|| categories.countByUserId(userId) > 0;
	}

	public PersonalDocumentDto document(String username) {
		return documentFor(userId(username));
	}

	public PersonalDocumentDto documentFor(Long userId) {
		Map<Long, String> taxFamilyCodes = new LinkedHashMap<>();
		taxFamilies.findByUserIdOrderByIdAsc(userId).forEach(row -> taxFamilyCodes.put(row.getId(), row.getCode()));
		Map<Long, String> utilFamilyCodes = new LinkedHashMap<>();
		utilityFamilies.findByUserIdOrderByIdAsc(userId).forEach(row -> utilFamilyCodes.put(row.getId(), row.getCode()));
		Map<Long, String> subFamilyCodes = new LinkedHashMap<>();
		subscriptionFamilies.findByUserIdOrderByIdAsc(userId).forEach(row -> subFamilyCodes.put(row.getId(), row.getCode()));
		Map<Long, String> rentalCodes = new LinkedHashMap<>();
		rentals.findByUserIdOrderByIdDesc(userId).forEach(row -> rentalCodes.put(row.getId(), row.getCode()));
		Map<Long, String> cardCodes = new LinkedHashMap<>();
		cards.findByUserIdOrderByIdDesc(userId).forEach(row -> cardCodes.put(row.getId(), row.getCode()));

		List<TaxDto> taxRows = taxes.findByUserIdOrderByIdDesc(userId).stream()
				.map(row -> mapper.toTax(row, taxFamilyCodes.getOrDefault(row.getFamilyId(), row.getCode()), null))
				.toList();
		List<TaxDto> taxesOut = new ArrayList<>();
		for (TaxDto tax : taxRows) {
			List<TaxDto> family = taxRows.stream().filter(other -> mapper.nvl(tax.familyId()).equals(mapper.nvl(other.familyId()))).toList();
			taxesOut.add(new TaxDto(tax.id(), tax.title(), tax.type(), tax.account(), tax.fyStart(), tax.half(), tax.period(),
					tax.amount(), tax.paidOn(), tax.nextDue(), tax.notes(), tax.familyId(), calc.currentTax(tax, family)));
		}
		List<UtilityDto> utilRows = utilities.findByUserIdOrderByIdDesc(userId).stream()
				.map(row -> mapper.toUtility(row, utilFamilyCodes.getOrDefault(row.getFamilyId(), row.getCode()), null))
				.toList();
		List<UtilityDto> utilsOut = new ArrayList<>();
		for (UtilityDto util : utilRows) {
			List<UtilityDto> family = utilRows.stream().filter(other -> mapper.nvl(util.familyId()).equals(mapper.nvl(other.familyId()))).toList();
			utilsOut.add(new UtilityDto(util.id(), util.name(), util.type(), util.account(), util.amount(), util.cycle(),
					util.validityDays(), util.startDate(), util.lastPaid(), util.nextDue(), util.status(), util.notes(),
					util.familyId(), calc.utilRole(util, family)));
		}
		List<CcPaymentDto> ccPayRows = ccPayments.findByUserIdOrderByIdDesc(userId).stream()
				.map(row -> mapper.toCcPayment(row, cardCodes.getOrDefault(row.getCardId(), "")))
				.toList();
		List<CreditCardDto> cardRows = new ArrayList<>();
		for (CreditCard row : cards.findByUserIdOrderByIdDesc(userId)) {
			List<String> paid = ccPayRows.stream().filter(p -> row.getCode().equals(p.cardId())).map(CcPaymentDto::periodKey).toList();
			CardCycleDto cycle = cardsCalc.openCycle(row.getCode(), row.getStatementDay(), row.getGracePeriodDays(),
					row.getBillingStartDay(), row.getBillingEndDay(), paid);
			cardRows.add(mapper.toCard(row, cycle, paid.contains(cycle.periodKey())));
		}
		return new PersonalDocumentDto(
				dues.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toDue).toList(),
				taxesOut,
				utilsOut,
				subscriptions.findByUserIdOrderByIdDesc(userId).stream()
						.map(row -> mapper.toSubscription(row, subFamilyCodes.getOrDefault(row.getFamilyId(), row.getCode()))).toList(),
				expenses.findByUserIdOrderByExpenseDateDescIdDesc(userId).stream().map(mapper::toExpense).toList(),
				purchases.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toPurchase).toList(),
				rentals.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toRental).toList(),
				rentPayments.findByUserIdOrderByIdDesc(userId).stream()
						.map(row -> mapper.toRentPayment(row, rentalCodes.getOrDefault(row.getRentalId(), ""))).toList(),
				subscriptionRenewals.findByUserIdOrderByIdDesc(userId).stream()
						.map(row -> mapper.toRenewal(row, subFamilyCodes.getOrDefault(row.getFamilyId(), ""))).toList(),
				cardRows,
				ccPayRows,
				ccReviews.findByUserIdOrderByIdDesc(userId).stream()
						.map(row -> mapper.toReview(row, cardCodes.getOrDefault(row.getCardId(), ""))).toList(),
				documents.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toFile).toList(),
				budgets.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toBudget).toList(),
				reminders.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toReminder).toList(),
				todos.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toTodo).toList(),
				mapper.toSettings(
						settings.findById(userId).orElse(null),
						categories.findByUserIdOrderBySortOrderAscIdAsc(userId),
						subcategories.findByUserIdOrderBySortOrderAscIdAsc(userId),
						paymentModes.findByUserIdOrderBySortOrderAscIdAsc(userId)));
	}

	public String rentalCode(Long userId, Long id) {
		return rentals.findById(id).filter(row -> userId.equals(row.getUserId())).map(Rental::getCode).orElse("");
	}

	public String cardCode(Long userId, Long id) {
		return cards.findById(id).filter(row -> userId.equals(row.getUserId())).map(CreditCard::getCode).orElse("");
	}

	public String taxFamilyCode(Long id, String fallback) {
		return taxFamilies.findById(id).map(row -> row.getCode()).orElse(fallback);
	}

	public String utilFamilyCode(Long id, String fallback) {
		return utilityFamilies.findById(id).map(row -> row.getCode()).orElse(fallback);
	}

	public String subFamilyCode(Long id, String fallback) {
		return subscriptionFamilies.findById(id).map(row -> row.getCode()).orElse(fallback);
	}
}
