package com.vickyshub.personal.board;

import com.vickyshub.personal.calc.PersonalStatus;
import com.vickyshub.personal.rental.RentalDto;

public record RentalBoardRow(
		RentalDto rental,
		PersonalStatus agreement,
		boolean rentPaid,
		String rentLabel,
		String rentPill,
		String rentMonth,
		String timingLabel,
		String dueDayLabel) {
}
