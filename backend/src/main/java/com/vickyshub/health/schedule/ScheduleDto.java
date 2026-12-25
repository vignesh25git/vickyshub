package com.vickyshub.health.schedule;

public record ScheduleDto(
		String date,
		String medId,
		String slot,
		String dose,
		String time) {
}
