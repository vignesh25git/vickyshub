package com.vickyshub.personal.board;

import com.vickyshub.personal.calc.PersonalStatus;
import com.vickyshub.personal.document.PersonalFileDto;

public record FileBoardRow(
		PersonalFileDto document,
		PersonalStatus status,
		boolean hasExpense,
		String expenseId) {
}
