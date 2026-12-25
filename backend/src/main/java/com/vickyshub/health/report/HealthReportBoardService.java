package com.vickyshub.health.report;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.vickyshub.health.common.HealthStore;
import com.vickyshub.health.dashboard.HealthDashboardService;
import com.vickyshub.health.dashboard.HealthOverviewDto;
import com.vickyshub.health.inventory.InventoryDto;
import com.vickyshub.health.medicine.MedicineDto;
import com.vickyshub.health.visit.VisitDto;
import com.vickyshub.health.vital.HealthVitalsBoardDto;
import com.vickyshub.health.vital.HealthVitalsBoardService;

@Service
public class HealthReportBoardService {

	private final HealthStore store;
	private final HealthDashboardService dashboard;
	private final HealthVitalsBoardService vitals;

	public HealthReportBoardService(HealthStore store, HealthDashboardService dashboard, HealthVitalsBoardService vitals) {
		this.store = store;
		this.dashboard = dashboard;
		this.vitals = vitals;
	}

	public HealthReportBoardDto board(String username) {
		HealthOverviewDto overview = dashboard.overview(username);
		HealthVitalsBoardDto vitalBoard = vitals.board(username);
		List<MedicineDto> medicines = store.medicines(store.userId(username)).stream().map(store.mapper()::toMedicine).toList();
		List<VisitDto> visits = store.mapper().visits(store.visits().findByUserIdOrderByVisitDateDescIdDesc(store.userId(username)));
		List<InventoryDto> inventory = store.inventoryDtos(store.userId(username));
		List<InventoryDto> low = dashboard.alerts(username);
		List<VisitDto> recentVisits = visits.stream()
				.sorted(Comparator.comparing(VisitDto::date, Comparator.nullsLast(Comparator.reverseOrder())))
				.limit(10)
				.toList();
		return new HealthReportBoardDto(
				overview.visitCount(),
				overview.activeMedicineCount(),
				overview.todayCompletionPct(),
				medicines,
				visits.stream().sorted(Comparator.comparing(VisitDto::date, Comparator.nullsLast(Comparator.reverseOrder()))).toList(),
				inventory,
				low,
				vitalBoard.readings(),
				vitalBoard.stats(),
				medicines.stream().filter(med -> "active".equals(med.status())).toList(),
				recentVisits,
				vitalBoard.readings().stream().limit(20).toList());
	}
}
