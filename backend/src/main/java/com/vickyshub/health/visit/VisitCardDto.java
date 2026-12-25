package com.vickyshub.health.visit;

public record VisitCardDto(
		VisitDto visit,
		String day,
		String month,
		Integer reviewDays,
		String reviewLabel,
		String reviewClass) {
}
