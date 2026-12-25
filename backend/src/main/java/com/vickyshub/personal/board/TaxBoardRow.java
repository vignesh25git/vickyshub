package com.vickyshub.personal.board;

import com.vickyshub.personal.tax.TaxDto;

public record TaxBoardRow(
		TaxDto tax,
		String periodLabel,
		boolean dueArrived,
		boolean hasExpense,
		String expenseId) {
}
