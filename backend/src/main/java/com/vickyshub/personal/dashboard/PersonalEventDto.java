package com.vickyshub.personal.dashboard;

public record PersonalEventDto(
		String date,
		String title,
		String sub,
		String kind,
		boolean renewed) {
}
