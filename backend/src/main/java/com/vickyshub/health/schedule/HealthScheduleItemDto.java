package com.vickyshub.health.schedule;

public record HealthScheduleItemDto(
		String medId,
		String name,
		String strength,
		String type,
		String timing,
		String frequency,
		String slot,
		String dose,
		String doseLabel,
		boolean done,
		int asNeededCount,
		String stockStatus,
		String stockQty,
		String stockLabel) {
}
