package com.vickyshub.dto;

public record HealthDashboardDto(
		int visitCount,
		int activeMedicineCount,
		int lowStockCount,
		int vitalCount,
		int todayDueCount,
		int todayDoneCount,
		boolean empty) {
}
