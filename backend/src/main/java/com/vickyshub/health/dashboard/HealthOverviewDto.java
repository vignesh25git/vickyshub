package com.vickyshub.health.dashboard;

import java.util.List;

import com.vickyshub.health.inventory.InventoryDto;
import com.vickyshub.health.visit.VisitDto;

public record HealthOverviewDto(
		int visitCount,
		int activeMedicineCount,
		int todayDueCount,
		int todayDoneCount,
		int todayCompletionPct,
		int runningLowCount,
		int outOfStockCount,
		int lowStockCount,
		boolean empty,
		VisitDto recentVisit,
		VisitDto upcomingReview,
		Integer upcomingDays,
		List<InventoryDto> lowStock) {
}
