package com.vickyshub.health.medicine;

public record MedicineDto(
		String id,
		String name,
		String strength,
		String type,
		String purpose,
		String morning,
		String afternoon,
		String night,
		String timing,
		String frequency,
		String start,
		String end,
		String prescribedBy,
		String remarks,
		String status,
		String updatedAt) {
}
