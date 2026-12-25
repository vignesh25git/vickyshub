package com.vickyshub.personal.common;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.personal.budget.BudgetDto;
import com.vickyshub.personal.budget.BudgetViewDto;
import com.vickyshub.personal.card.CcPaymentDto;
import com.vickyshub.personal.card.CcStatementReviewDto;
import com.vickyshub.personal.card.CreditCardDto;
import com.vickyshub.personal.dashboard.PersonalDashboardDto;
import com.vickyshub.personal.dashboard.PersonalGraphsDto;
import com.vickyshub.personal.document.PersonalDocumentDto;
import com.vickyshub.personal.document.PersonalFileDto;
import com.vickyshub.personal.due.DueDto;
import com.vickyshub.personal.expense.ExpenseDto;
import com.vickyshub.personal.purchase.PurchaseDto;
import com.vickyshub.personal.reminder.ReminderDto;
import com.vickyshub.personal.rental.RentPaymentDto;
import com.vickyshub.personal.rental.RentalDto;
import com.vickyshub.personal.setting.SettingsDto;
import com.vickyshub.personal.subscription.SubscriptionDto;
import com.vickyshub.personal.subscription.SubscriptionRenewalDto;
import com.vickyshub.personal.tax.TaxDto;
import com.vickyshub.personal.todo.TodoDto;
import com.vickyshub.personal.utility.UtilityDto;

@RestController
@RequestMapping("/api/personal")
public class PersonalController {

	private final PersonalService personal;

	public PersonalController(PersonalService personal) {
		this.personal = personal;
	}

	@GetMapping
	public PersonalDocumentDto document(Authentication authentication) {
		return personal.document(authentication.getName());
	}

	@GetMapping("/dashboard")
	public PersonalDashboardDto dashboard(Authentication authentication) {
		return personal.dashboard(authentication.getName());
	}

	@GetMapping("/dues")
	public List<DueDto> dues(Authentication authentication) {
		return personal.dues(authentication.getName());
	}

	@PostMapping("/dues")
	@ResponseStatus(HttpStatus.CREATED)
	public DueDto createDue(Authentication authentication, @RequestBody DueDto request) {
		return personal.createDue(authentication.getName(), request);
	}

	@PutMapping("/dues/{code}")
	public DueDto updateDue(Authentication authentication, @PathVariable String code, @RequestBody DueDto request) {
		return personal.updateDue(authentication.getName(), code, request);
	}

	@DeleteMapping("/dues/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteDue(Authentication authentication, @PathVariable String code) {
		personal.deleteDue(authentication.getName(), code);
	}

	@GetMapping("/todos")
	public List<TodoDto> todos(Authentication authentication) {
		return personal.todos(authentication.getName());
	}

	@PostMapping("/todos")
	@ResponseStatus(HttpStatus.CREATED)
	public TodoDto createTodo(Authentication authentication, @RequestBody TodoDto request) {
		return personal.createTodo(authentication.getName(), request);
	}

	@PutMapping("/todos/{code}")
	public TodoDto updateTodo(Authentication authentication, @PathVariable String code, @RequestBody TodoDto request) {
		return personal.updateTodo(authentication.getName(), code, request);
	}

	@DeleteMapping("/todos/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteTodo(Authentication authentication, @PathVariable String code) {
		personal.deleteTodo(authentication.getName(), code);
	}

	@GetMapping("/taxes")
	public List<TaxDto> taxes(Authentication authentication) {
		return personal.taxes(authentication.getName());
	}

	@PostMapping("/taxes")
	@ResponseStatus(HttpStatus.CREATED)
	public TaxDto createTax(Authentication authentication, @RequestBody TaxDto request) {
		return personal.createTax(authentication.getName(), request);
	}

	@PutMapping("/taxes/{code}")
	public TaxDto updateTax(Authentication authentication, @PathVariable String code, @RequestBody TaxDto request) {
		return personal.updateTax(authentication.getName(), code, request);
	}

	@DeleteMapping("/taxes/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteTax(Authentication authentication, @PathVariable String code) {
		personal.deleteTax(authentication.getName(), code);
	}

	@GetMapping("/utilities")
	public List<UtilityDto> utilities(Authentication authentication) {
		return personal.utilities(authentication.getName());
	}

	@PostMapping("/utilities")
	@ResponseStatus(HttpStatus.CREATED)
	public UtilityDto createUtility(Authentication authentication, @RequestBody UtilityDto request) {
		return personal.createUtility(authentication.getName(), request);
	}

	@PutMapping("/utilities/{code}")
	public UtilityDto updateUtility(Authentication authentication, @PathVariable String code, @RequestBody UtilityDto request) {
		return personal.updateUtility(authentication.getName(), code, request);
	}

	@DeleteMapping("/utilities/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteUtility(Authentication authentication, @PathVariable String code) {
		personal.deleteUtility(authentication.getName(), code);
	}

	@GetMapping("/subscriptions")
	public List<SubscriptionDto> subscriptions(Authentication authentication) {
		return personal.subscriptions(authentication.getName());
	}

	@PostMapping("/subscriptions")
	@ResponseStatus(HttpStatus.CREATED)
	public SubscriptionDto createSubscription(Authentication authentication, @RequestBody SubscriptionDto request) {
		return personal.createSubscription(authentication.getName(), request);
	}

	@PutMapping("/subscriptions/{code}")
	public SubscriptionDto updateSubscription(Authentication authentication, @PathVariable String code, @RequestBody SubscriptionDto request) {
		return personal.updateSubscription(authentication.getName(), code, request);
	}

	@DeleteMapping("/subscriptions/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteSubscription(Authentication authentication, @PathVariable String code) {
		personal.deleteSubscription(authentication.getName(), code);
	}

	@PostMapping("/subscription-renewals")
	@ResponseStatus(HttpStatus.CREATED)
	public SubscriptionRenewalDto createRenewal(Authentication authentication, @RequestBody SubscriptionRenewalDto request) {
		return personal.createRenewal(authentication.getName(), request);
	}

	@PutMapping("/subscription-renewals/{code}")
	public SubscriptionRenewalDto updateRenewal(Authentication authentication, @PathVariable String code, @RequestBody SubscriptionRenewalDto request) {
		return personal.updateRenewal(authentication.getName(), code, request);
	}

	@DeleteMapping("/subscription-renewals/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteRenewal(Authentication authentication, @PathVariable String code) {
		personal.deleteRenewal(authentication.getName(), code);
	}

	@GetMapping("/expenses")
	public List<ExpenseDto> expenses(Authentication authentication) {
		return personal.expenses(authentication.getName());
	}

	@PostMapping("/expenses")
	@ResponseStatus(HttpStatus.CREATED)
	public ExpenseDto createExpense(Authentication authentication, @RequestBody ExpenseDto request) {
		return personal.createExpense(authentication.getName(), request);
	}

	@PutMapping("/expenses/{code}")
	public ExpenseDto updateExpense(Authentication authentication, @PathVariable String code, @RequestBody ExpenseDto request) {
		return personal.updateExpense(authentication.getName(), code, request);
	}

	@DeleteMapping("/expenses/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteExpense(Authentication authentication, @PathVariable String code) {
		personal.deleteExpense(authentication.getName(), code);
	}

	@GetMapping("/purchases")
	public List<PurchaseDto> purchases(Authentication authentication) {
		return personal.purchases(authentication.getName());
	}

	@PostMapping("/purchases")
	@ResponseStatus(HttpStatus.CREATED)
	public PurchaseDto createPurchase(Authentication authentication, @RequestBody PurchaseDto request) {
		return personal.createPurchase(authentication.getName(), request);
	}

	@PutMapping("/purchases/{code}")
	public PurchaseDto updatePurchase(Authentication authentication, @PathVariable String code, @RequestBody PurchaseDto request) {
		return personal.updatePurchase(authentication.getName(), code, request);
	}

	@DeleteMapping("/purchases/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deletePurchase(Authentication authentication, @PathVariable String code) {
		personal.deletePurchase(authentication.getName(), code);
	}

	@GetMapping("/documents")
	public List<PersonalFileDto> documents(Authentication authentication) {
		return personal.files(authentication.getName());
	}

	@PostMapping("/documents")
	@ResponseStatus(HttpStatus.CREATED)
	public PersonalFileDto createFile(Authentication authentication, @RequestBody PersonalFileDto request) {
		return personal.createFile(authentication.getName(), request);
	}

	@PutMapping("/documents/{code}")
	public PersonalFileDto updateFile(Authentication authentication, @PathVariable String code, @RequestBody PersonalFileDto request) {
		return personal.updateFile(authentication.getName(), code, request);
	}

	@DeleteMapping("/documents/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteFile(Authentication authentication, @PathVariable String code) {
		personal.deleteFile(authentication.getName(), code);
	}

	@GetMapping("/rentals")
	public List<RentalDto> rentals(Authentication authentication) {
		return personal.rentals(authentication.getName());
	}

	@PostMapping("/rentals")
	@ResponseStatus(HttpStatus.CREATED)
	public RentalDto createRental(Authentication authentication, @RequestBody RentalDto request) {
		return personal.createRental(authentication.getName(), request);
	}

	@PutMapping("/rentals/{code}")
	public RentalDto updateRental(Authentication authentication, @PathVariable String code, @RequestBody RentalDto request) {
		return personal.updateRental(authentication.getName(), code, request);
	}

	@DeleteMapping("/rentals/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteRental(Authentication authentication, @PathVariable String code) {
		personal.deleteRental(authentication.getName(), code);
	}

	@PostMapping("/rent-payments")
	@ResponseStatus(HttpStatus.CREATED)
	public RentPaymentDto createRentPayment(Authentication authentication, @RequestBody RentPaymentDto request) {
		return personal.createRentPayment(authentication.getName(), request);
	}

	@PutMapping("/rent-payments/{code}")
	public RentPaymentDto updateRentPayment(Authentication authentication, @PathVariable String code, @RequestBody RentPaymentDto request) {
		return personal.updateRentPayment(authentication.getName(), code, request);
	}

	@DeleteMapping("/rent-payments/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteRentPayment(Authentication authentication, @PathVariable String code) {
		personal.deleteRentPayment(authentication.getName(), code);
	}

	@GetMapping("/cards")
	public List<CreditCardDto> cards(Authentication authentication) {
		return personal.cards(authentication.getName());
	}

	@PostMapping("/cards")
	@ResponseStatus(HttpStatus.CREATED)
	public CreditCardDto createCard(Authentication authentication, @RequestBody CreditCardDto request) {
		return personal.createCard(authentication.getName(), request);
	}

	@PutMapping("/cards/{code}")
	public CreditCardDto updateCard(Authentication authentication, @PathVariable String code, @RequestBody CreditCardDto request) {
		return personal.updateCard(authentication.getName(), code, request);
	}

	@DeleteMapping("/cards/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteCard(Authentication authentication, @PathVariable String code) {
		personal.deleteCard(authentication.getName(), code);
	}

	@PostMapping("/card-payments")
	@ResponseStatus(HttpStatus.CREATED)
	public CcPaymentDto createCcPayment(Authentication authentication, @RequestBody CcPaymentDto request) {
		return personal.createCcPayment(authentication.getName(), request);
	}

	@PutMapping("/card-payments/{code}")
	public CcPaymentDto updateCcPayment(Authentication authentication, @PathVariable String code, @RequestBody CcPaymentDto request) {
		return personal.updateCcPayment(authentication.getName(), code, request);
	}

	@DeleteMapping("/card-payments/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteCcPayment(Authentication authentication, @PathVariable String code) {
		personal.deleteCcPayment(authentication.getName(), code);
	}

	@PostMapping("/card-reviews")
	public CcStatementReviewDto createReview(Authentication authentication, @RequestBody CcStatementReviewDto request) {
		return personal.createReview(authentication.getName(), request);
	}

	@DeleteMapping("/card-reviews/{cardCode}/{periodKey}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteReview(Authentication authentication, @PathVariable String cardCode, @PathVariable String periodKey) {
		personal.deleteReview(authentication.getName(), cardCode, periodKey);
	}

	@PostMapping("/budgets")
	@ResponseStatus(HttpStatus.CREATED)
	public BudgetDto createBudget(Authentication authentication, @RequestBody BudgetDto request) {
		return personal.createBudget(authentication.getName(), request);
	}

	@PutMapping("/budgets/{code}")
	public BudgetDto updateBudget(Authentication authentication, @PathVariable String code, @RequestBody BudgetDto request) {
		return personal.updateBudget(authentication.getName(), code, request);
	}

	@DeleteMapping("/budgets/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteBudget(Authentication authentication, @PathVariable String code) {
		personal.deleteBudget(authentication.getName(), code);
	}

	@GetMapping("/reminders")
	public List<ReminderDto> reminders(Authentication authentication) {
		return personal.reminders(authentication.getName());
	}

	@PostMapping("/reminders")
	@ResponseStatus(HttpStatus.CREATED)
	public ReminderDto createReminder(Authentication authentication, @RequestBody ReminderDto request) {
		return personal.createReminder(authentication.getName(), request);
	}

	@PutMapping("/reminders/{code}")
	public ReminderDto updateReminder(Authentication authentication, @PathVariable String code, @RequestBody ReminderDto request) {
		return personal.updateReminder(authentication.getName(), code, request);
	}

	@DeleteMapping("/reminders/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteReminder(Authentication authentication, @PathVariable String code) {
		personal.deleteReminder(authentication.getName(), code);
	}

	@GetMapping("/settings")
	public SettingsDto settings(Authentication authentication) {
		return personal.settingsView(authentication.getName());
	}

	@PutMapping("/settings")
	public SettingsDto saveSettings(Authentication authentication, @RequestBody SettingsDto request) {
		return personal.saveSettings(authentication.getName(), request);
	}

	@GetMapping("/budget")
	public BudgetViewDto budget(Authentication authentication, @RequestParam(required = false) String month) {
		return personal.budget(authentication.getName(), month);
	}

	@GetMapping("/graphs")
	public PersonalGraphsDto graphs(Authentication authentication, @RequestParam(required = false) String month) {
		return personal.graphs(authentication.getName(), month);
	}

	@GetMapping("/export")
	public PersonalDocumentDto export(Authentication authentication) {
		return personal.document(authentication.getName());
	}

	@PostMapping("/backup")
	public PersonalDocumentDto backup(Authentication authentication, @RequestBody PersonalDocumentDto body) {
		return personal.replaceFromBackup(authentication.getName(), body);
	}
}
