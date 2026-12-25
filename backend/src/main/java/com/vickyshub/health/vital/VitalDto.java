package com.vickyshub.health.vital;

public record VitalDto(
		String id,
		String date,
		String time,
		String bp,
		String sugar,
		String spo2,
		String temp,
		String pulse,
		String comment,
		String createdAt) {
}
