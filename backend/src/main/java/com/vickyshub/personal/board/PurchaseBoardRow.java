package com.vickyshub.personal.board;

import com.vickyshub.personal.calc.PersonalStatus;
import com.vickyshub.personal.purchase.PurchaseDto;

public record PurchaseBoardRow(
		PurchaseDto purchase,
		PersonalStatus warranty,
		PersonalStatus returnStatus,
		boolean hasExpense,
		String expenseId) {
}
