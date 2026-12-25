package com.vickyshub.health.vital;

public record HealthVitalRowDto(
		String id,
		String date,
		String time,
		String bp,
		String sugar,
		String spo2,
		String temp,
		String pulse,
		String comment,
		String bpStatus,
		String sugarStatus,
		String spo2Status,
		String tempStatus,
		String pulseStatus) {
}
