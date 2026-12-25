package com.vickyshub.personal.common;

import java.util.List;

import org.springframework.stereotype.Service;

import com.vickyshub.personal.backup.PersonalBackupService;
import com.vickyshub.personal.budget.BudgetDto;
import com.vickyshub.personal.budget.BudgetService;
import com.vickyshub.personal.budget.BudgetViewDto;
import com.vickyshub.personal.card.CcPaymentDto;
import com.vickyshub.personal.card.CcStatementReviewDto;
import com.vickyshub.personal.card.CreditCardDto;
import com.vickyshub.personal.card.CreditCardService;
import com.vickyshub.personal.dashboard.PersonalDashboardDto;
import com.vickyshub.personal.dashboard.PersonalDashboardService;
import com.vickyshub.personal.dashboard.PersonalGraphsDto;
import com.vickyshub.personal.document.PersonalDocumentDto;
import com.vickyshub.personal.document.PersonalFileDto;
import com.vickyshub.personal.document.PersonalFileService;
import com.vickyshub.personal.due.DueDto;
import com.vickyshub.personal.due.DueService;
import com.vickyshub.personal.expense.ExpenseDto;
import com.vickyshub.personal.expense.ExpenseService;
import com.vickyshub.personal.purchase.PersonalPurchaseService;
import com.vickyshub.personal.purchase.PurchaseDto;
import com.vickyshub.personal.reminder.ReminderDto;
import com.vickyshub.personal.reminder.ReminderService;
import com.vickyshub.personal.rental.RentPaymentDto;
import com.vickyshub.personal.rental.RentalDto;
import com.vickyshub.personal.rental.RentalService;
import com.vickyshub.personal.setting.PersonalSettingService;
import com.vickyshub.personal.setting.SettingsDto;
import com.vickyshub.personal.subscription.SubscriptionDto;
import com.vickyshub.personal.subscription.SubscriptionRenewalDto;
import com.vickyshub.personal.subscription.SubscriptionService;
import com.vickyshub.personal.tax.PersonalTaxService;
import com.vickyshub.personal.tax.TaxDto;
import com.vickyshub.personal.todo.TodoDto;
import com.vickyshub.personal.todo.TodoService;
import com.vickyshub.personal.utility.UtilityDto;
import com.vickyshub.personal.utility.UtilityService;

@Service
public class PersonalService {

	private final PersonalStore store;
	private final PersonalDashboardService dashboard;
	private final PersonalBackupService backups;
	private final DueService dues;
	private final TodoService todos;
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
	private final PersonalSettingService settings;

	public PersonalService(
			PersonalStore store, PersonalDashboardService dashboard, PersonalBackupService backups, DueService dues,
			TodoService todos, PersonalTaxService taxes, UtilityService utilities, SubscriptionService subscriptions,
			ExpenseService expenses, PersonalPurchaseService purchases, PersonalFileService files, RentalService rentals,
			CreditCardService cards, BudgetService budgets, ReminderService reminders, PersonalSettingService settings) {
		this.store = store;
		this.dashboard = dashboard;
		this.backups = backups;
		this.dues = dues;
		this.todos = todos;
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
		this.settings = settings;
	}

	public boolean hasRows(Long userId) {
		return store.hasRows(userId);
	}

	public PersonalDocumentDto document(String username) {
		return store.document(username);
	}

	public PersonalDashboardDto dashboard(String username) {
		return dashboard.dashboard(username);
	}

	public BudgetViewDto budget(String username, String month) {
		return dashboard.budget(username, month);
	}

	public PersonalGraphsDto graphs(String username, String month) {
		return dashboard.graphs(username, month);
	}

	public List<DueDto> dues(String username) { return dues.list(username); }
	public List<TodoDto> todos(String username) { return todos.list(username); }
	public List<TaxDto> taxes(String username) { return taxes.list(username); }
	public List<UtilityDto> utilities(String username) { return utilities.list(username); }
	public List<SubscriptionDto> subscriptions(String username) { return subscriptions.list(username); }
	public List<ExpenseDto> expenses(String username) { return expenses.list(username); }
	public List<PurchaseDto> purchases(String username) { return purchases.list(username); }
	public List<PersonalFileDto> files(String username) { return files.list(username); }
	public List<RentalDto> rentals(String username) { return rentals.list(username); }
	public List<CreditCardDto> cards(String username) { return cards.list(username); }
	public List<ReminderDto> reminders(String username) { return reminders.list(username); }
	public SettingsDto settingsView(String username) { return settings.view(username); }

	public PersonalDocumentDto replaceFromBackup(String username, PersonalDocumentDto root) {
		return backups.replaceFromBackup(username, root);
	}

	public void migrate(String username, PersonalDocumentDto root) {
		backups.migrate(username, root);
	}

	public DueDto createDue(String username, DueDto dto) { return dues.create(username, dto); }
	public DueDto updateDue(String username, String code, DueDto dto) { return dues.update(username, code, dto); }
	public void deleteDue(String username, String code) { dues.delete(username, code); }

	public TaxDto createTax(String username, TaxDto dto) { return taxes.create(username, dto); }
	public TaxDto updateTax(String username, String code, TaxDto dto) { return taxes.update(username, code, dto); }
	public void deleteTax(String username, String code) { taxes.delete(username, code); }

	public UtilityDto createUtility(String username, UtilityDto dto) { return utilities.create(username, dto); }
	public UtilityDto updateUtility(String username, String code, UtilityDto dto) { return utilities.update(username, code, dto); }
	public void deleteUtility(String username, String code) { utilities.delete(username, code); }

	public SubscriptionDto createSubscription(String username, SubscriptionDto dto) { return subscriptions.create(username, dto); }
	public SubscriptionDto updateSubscription(String username, String code, SubscriptionDto dto) { return subscriptions.update(username, code, dto); }
	public void deleteSubscription(String username, String code) { subscriptions.delete(username, code); }

	public SubscriptionRenewalDto createRenewal(String username, SubscriptionRenewalDto dto) { return subscriptions.createRenewal(username, dto); }
	public SubscriptionRenewalDto updateRenewal(String username, String code, SubscriptionRenewalDto dto) { return subscriptions.updateRenewal(username, code, dto); }
	public void deleteRenewal(String username, String code) { subscriptions.deleteRenewal(username, code); }

	public ExpenseDto createExpense(String username, ExpenseDto dto) { return expenses.create(username, dto); }
	public ExpenseDto updateExpense(String username, String code, ExpenseDto dto) { return expenses.update(username, code, dto); }
	public void deleteExpense(String username, String code) { expenses.delete(username, code); }

	public PurchaseDto createPurchase(String username, PurchaseDto dto) { return purchases.create(username, dto); }
	public PurchaseDto updatePurchase(String username, String code, PurchaseDto dto) { return purchases.update(username, code, dto); }
	public void deletePurchase(String username, String code) { purchases.delete(username, code); }

	public PersonalFileDto createFile(String username, PersonalFileDto dto) { return files.create(username, dto); }
	public PersonalFileDto updateFile(String username, String code, PersonalFileDto dto) { return files.update(username, code, dto); }
	public void deleteFile(String username, String code) { files.delete(username, code); }

	public RentalDto createRental(String username, RentalDto dto) { return rentals.create(username, dto); }
	public RentalDto updateRental(String username, String code, RentalDto dto) { return rentals.update(username, code, dto); }
	public void deleteRental(String username, String code) { rentals.delete(username, code); }

	public RentPaymentDto createRentPayment(String username, RentPaymentDto dto) { return rentals.createPayment(username, dto); }
	public RentPaymentDto updateRentPayment(String username, String code, RentPaymentDto dto) { return rentals.updatePayment(username, code, dto); }
	public void deleteRentPayment(String username, String code) { rentals.deletePayment(username, code); }

	public CreditCardDto createCard(String username, CreditCardDto dto) { return cards.create(username, dto); }
	public CreditCardDto updateCard(String username, String code, CreditCardDto dto) { return cards.update(username, code, dto); }
	public void deleteCard(String username, String code) { cards.delete(username, code); }

	public CcPaymentDto createCcPayment(String username, CcPaymentDto dto) { return cards.createPayment(username, dto); }
	public CcPaymentDto updateCcPayment(String username, String code, CcPaymentDto dto) { return cards.updatePayment(username, code, dto); }
	public void deleteCcPayment(String username, String code) { cards.deletePayment(username, code); }

	public CcStatementReviewDto createReview(String username, CcStatementReviewDto dto) { return cards.createReview(username, dto); }
	public void deleteReview(String username, String cardCode, String periodKey) { cards.deleteReview(username, cardCode, periodKey); }

	public BudgetDto createBudget(String username, BudgetDto dto) { return budgets.create(username, dto); }
	public BudgetDto updateBudget(String username, String code, BudgetDto dto) { return budgets.update(username, code, dto); }
	public void deleteBudget(String username, String code) { budgets.delete(username, code); }

	public ReminderDto createReminder(String username, ReminderDto dto) { return reminders.create(username, dto); }
	public ReminderDto updateReminder(String username, String code, ReminderDto dto) { return reminders.update(username, code, dto); }
	public void deleteReminder(String username, String code) { reminders.delete(username, code); }

	public TodoDto createTodo(String username, TodoDto dto) { return todos.create(username, dto); }
	public TodoDto updateTodo(String username, String code, TodoDto dto) { return todos.update(username, code, dto); }
	public void deleteTodo(String username, String code) { todos.delete(username, code); }

	public SettingsDto saveSettings(String username, SettingsDto dto) { return settings.save(username, dto); }
}
