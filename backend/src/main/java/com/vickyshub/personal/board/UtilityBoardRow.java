package com.vickyshub.personal.board;

import com.vickyshub.personal.calc.PersonalStatus;
import com.vickyshub.personal.utility.UtilityDto;

public record UtilityBoardRow(
		UtilityDto utility,
		PersonalStatus status,
		boolean current,
		boolean alreadyRenewed,
		boolean hasExpense,
		String expenseId,
		String startDate) {
}
