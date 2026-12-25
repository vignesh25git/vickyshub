package com.vickyshub.personal.board;

public record CardAlertRow(
		String cardId,
		String name,
		String periodKey,
		String dueDate,
		String statementDate,
		Integer days,
		Integer sinceStatement) {
}
