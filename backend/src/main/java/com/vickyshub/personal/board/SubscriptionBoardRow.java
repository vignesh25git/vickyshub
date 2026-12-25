package com.vickyshub.personal.board;

import com.vickyshub.personal.calc.PersonalStatus;
import com.vickyshub.personal.subscription.SubscriptionDto;

public record SubscriptionBoardRow(
		SubscriptionDto subscription,
		PersonalStatus status,
		boolean current,
		boolean oneTime,
		boolean hasExpense,
		String expenseId) {
}
