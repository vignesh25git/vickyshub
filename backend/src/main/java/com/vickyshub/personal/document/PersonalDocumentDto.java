package com.vickyshub.personal.document;

import java.util.List;

import com.vickyshub.personal.budget.BudgetDto;
import com.vickyshub.personal.card.CcPaymentDto;
import com.vickyshub.personal.card.CcStatementReviewDto;
import com.vickyshub.personal.card.CreditCardDto;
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

public record PersonalDocumentDto(
		List<DueDto> dues,
		List<TaxDto> taxes,
		List<UtilityDto> utilities,
		List<SubscriptionDto> subscriptions,
		List<ExpenseDto> expenses,
		List<PurchaseDto> purchases,
		List<RentalDto> rentals,
		List<RentPaymentDto> rentPayments,
		List<SubscriptionRenewalDto> subRenewalLog,
		List<CreditCardDto> creditCards,
		List<CcPaymentDto> ccPayments,
		List<CcStatementReviewDto> ccStmtReviews,
		List<PersonalFileDto> documents,
		List<BudgetDto> budgets,
		List<ReminderDto> reminders,
		List<TodoDto> todos,
		SettingsDto settings) {
}
