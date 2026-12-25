package com.vickyshub.personal.board;

public record RentalAlertRow(
		String title,
		String tenant,
		String agreementEnd,
		Integer days,
		String timingLabel,
		String dueDayLabel) {
}
