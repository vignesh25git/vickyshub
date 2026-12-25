package com.vickyshub.personal.board;

import com.vickyshub.personal.calc.PersonalDueLabel;

public record PersonalEventBoard(
		String date,
		String title,
		String sub,
		String kind,
		boolean renewed,
		PersonalDueLabel due,
		Integer days) {
}
