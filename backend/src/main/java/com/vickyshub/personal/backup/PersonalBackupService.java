package com.vickyshub.personal.backup;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.personal.budget.BudgetService;
import com.vickyshub.personal.card.CreditCardService;
import com.vickyshub.personal.common.PersonalSeed;
import com.vickyshub.personal.common.PersonalStore;
import com.vickyshub.personal.document.PersonalDocumentDto;
import com.vickyshub.personal.document.PersonalFileService;
import com.vickyshub.personal.due.DueService;
import com.vickyshub.personal.expense.ExpenseService;
import com.vickyshub.personal.purchase.PersonalPurchaseService;
import com.vickyshub.personal.reminder.ReminderService;
import com.vickyshub.personal.rental.RentalService;
import com.vickyshub.personal.subscription.SubscriptionService;
import com.vickyshub.personal.tax.PersonalTaxService;
import com.vickyshub.personal.todo.TodoService;
import com.vickyshub.personal.utility.UtilityService;

@Service
public class PersonalBackupService {

	private final PersonalStore store;
	private final PersonalSeed seed;
	private final DueService dues;
	private final PersonalTaxService taxes;
	private final UtilityService utilities;
	private final SubscriptionService subscriptions;
	private final ExpenseService expenses;
	private final PersonalPurchaseService purchases;
	private final PersonalFileService files;
	private final RentalService rentals;
	private final CreditCardService cards;
	private final BudgetService budgets;
	private final ReminderService reminders;
	private final TodoService todos;

	public PersonalBackupService(
			PersonalStore store, PersonalSeed seed, DueService dues, PersonalTaxService taxes, UtilityService utilities,
			SubscriptionService subscriptions, ExpenseService expenses, PersonalPurchaseService purchases, PersonalFileService files,
			RentalService rentals, CreditCardService cards, BudgetService budgets, ReminderService reminders, TodoService todos) {
		this.store = store;
		this.seed = seed;
		this.dues = dues;
		this.taxes = taxes;
		this.utilities = utilities;
		this.subscriptions = subscriptions;
		this.expenses = expenses;
		this.purchases = purchases;
		this.files = files;
		this.rentals = rentals;
		this.cards = cards;
		this.budgets = budgets;
		this.reminders = reminders;
		this.todos = todos;
	}

	public PersonalDocumentDto export(String username) {
		return store.document(username);
	}

	@Transactional
	public PersonalDocumentDto replaceFromBackup(String username, PersonalDocumentDto root) {
		migrate(username, root);
		return store.document(username);
	}

	@Transactional
	public void migrate(String username, PersonalDocumentDto root) {
		Long userId = store.userId(username);
		seed.clear(userId);
		if (root == null) {
			seed.seedDefaults(userId, null);
			return;
		}
		seed.seedDefaults(userId, root.settings());
		list(root.dues()).forEach(dto -> dues.create(username, dto));
		list(root.taxes()).forEach(dto -> taxes.create(username, dto));
		list(root.utilities()).forEach(dto -> utilities.create(username, dto));
		list(root.subscriptions()).forEach(dto -> subscriptions.create(username, dto));
		list(root.subRenewalLog()).forEach(dto -> subscriptions.createRenewal(username, dto));
		list(root.expenses()).forEach(dto -> {
			if (dto != null && dto.date() != null && !dto.date().isBlank()) {
				expenses.create(username, dto);
			}
		});
		list(root.purchases()).forEach(dto -> purchases.create(username, dto));
		list(root.documents()).forEach(dto -> files.create(username, dto));
		list(root.rentals()).forEach(dto -> rentals.create(username, dto));
		list(root.rentPayments()).forEach(dto -> rentals.createPayment(username, dto));
		list(root.creditCards()).forEach(dto -> cards.create(username, dto));
		list(root.ccPayments()).forEach(dto -> cards.createPayment(username, dto));
		list(root.ccStmtReviews()).forEach(dto -> cards.createReview(username, dto));
		list(root.budgets()).forEach(dto -> budgets.create(username, dto));
		list(root.reminders()).forEach(dto -> reminders.create(username, dto));
		list(root.todos()).forEach(dto -> todos.create(username, dto));
	}

	private <T> List<T> list(List<T> value) {
		return value == null ? List.of() : value;
	}
}
