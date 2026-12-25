package com.vickyshub.personal.board;

import java.util.List;

import com.vickyshub.personal.budget.BudgetViewDto;
import com.vickyshub.personal.dashboard.PersonalBadgesDto;
import com.vickyshub.personal.dashboard.PersonalDashboardDto;
import com.vickyshub.personal.dashboard.PersonalGraphsDto;
import com.vickyshub.personal.document.PersonalDocumentDto;
import com.vickyshub.personal.reminder.ReminderDto;
import com.vickyshub.personal.todo.TodoDto;

public record PersonalBoardDto(
		String today,
		String currentMonth,
		PersonalDocumentDto document,
		PersonalDashboardDto dashboard,
		PersonalBadgesDto badges,
		List<PersonalEventBoard> attention,
		List<PersonalEventBoard> upcoming,
		List<ReminderDto> openReminders,
		List<RentalAlertRow> rentalAlerts,
		List<CardAlertRow> statementAlerts,
		List<CardAlertRow> cardAlerts,
		List<DueBoardRow> dues,
		List<TaxBoardRow> taxes,
		TaxBoardStats taxStats,
		List<UtilityBoardRow> utilities,
		UtilityBoardStats utilityStats,
		List<SubscriptionBoardRow> subscriptions,
		ExpenseBoardDto expenses,
		BudgetViewDto budget,
		PersonalGraphsDto graphs,
		List<PurchaseBoardRow> purchases,
		List<FileBoardRow> documents,
		List<RentalBoardRow> rentals,
		RentalBoardStats rentalStats,
		List<CardBoardRow> cards,
		CardBoardStats cardStats,
		List<ReminderBoardRow> reminders,
		List<TodoDto> todos,
		PersonalTodayDto todayTab) {
}
