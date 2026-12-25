package com.vickyshub.health.visit;

public record VisitDto(
		String id,
		String date,
		String time,
		String hospital,
		String doctor,
		String spec,
		String reason,
		String symptoms,
		String diagnosis,
		String bp,
		String sugar,
		String weight,
		String temp,
		String o2,
		String notes,
		String nextReview,
		String createdAt) {
}
