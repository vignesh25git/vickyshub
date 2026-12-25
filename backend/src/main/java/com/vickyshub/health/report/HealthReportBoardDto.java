package com.vickyshub.health.report;

import java.util.List;

import com.vickyshub.health.inventory.InventoryDto;
import com.vickyshub.health.medicine.MedicineDto;
import com.vickyshub.health.visit.VisitDto;
import com.vickyshub.health.vital.HealthVitalRowDto;
import com.vickyshub.health.vital.HealthVitalStatDto;

public record HealthReportBoardDto(
		int visitCount,
		int activeMedicineCount,
		int todayCompletionPct,
		List<MedicineDto> medicines,
		List<VisitDto> visits,
		List<InventoryDto> inventory,
		List<InventoryDto> lowStock,
		List<HealthVitalRowDto> vitals,
		List<HealthVitalStatDto> vitalStats,
		List<MedicineDto> activeMedicines,
		List<VisitDto> recentVisits,
		List<HealthVitalRowDto> recentVitals) {
}
