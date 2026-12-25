package com.vickyshub.personal.reminder;

public record ReminderDto(
		String id,
		String title,
		String dueDate,
		String notes,
		Boolean done) {
}
