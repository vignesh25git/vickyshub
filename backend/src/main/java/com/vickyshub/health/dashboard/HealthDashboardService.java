package com.vickyshub.health.dashboard;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.vickyshub.health.common.HealthStore;
import com.vickyshub.health.inventory.InventoryDto;
import com.vickyshub.health.medicine.Medicine;
import com.vickyshub.health.schedule.HealthScheduleBoardDto;
import com.vickyshub.health.schedule.ScheduleService;
import com.vickyshub.health.visit.VisitDto;

@Service
public class HealthDashboardService {

	private final HealthStore store;
	private final ScheduleService schedule;

	public HealthDashboardService(HealthStore store, ScheduleService schedule) {
		this.store = store;
		this.schedule = schedule;
	}

	public HealthDashboardDto dashboard(String username) {
		HealthOverviewDto overview = overview(username);
		return new HealthDashboardDto(
				overview.visitCount(),
				overview.activeMedicineCount(),
				overview.lowStockCount(),
				(int) store.vitals().countByUserId(store.userId(username)),
				overview.todayDueCount(),
				overview.todayDoneCount(),
				overview.empty());
	}

	public HealthOverviewDto overview(String username) {
		Long userId = store.userId(username);
		List<Medicine> meds = store.medicines(userId);
		List<InventoryDto> stock = store.inventoryDtos(userId);
		HealthScheduleBoardDto board = schedule.board(username, store.calc().today().toString());
		List<InventoryDto> low = stock.stream()
				.filter(item -> !"ok".equals(item.status()) && Boolean.TRUE.equals(item.active()))
				.toList();
		int runningLow = (int) low.stream().filter(item -> "low".equals(item.status())).count();
		int out = (int) low.stream().filter(item -> "out".equals(item.status())).count();
		boolean empty = store.visits().countByUserId(userId) == 0 && store.medicineRepo().countByUserId(userId) == 0
				&& store.inventory().countByUserId(userId) == 0 && store.vitals().countByUserId(userId) == 0;
		List<VisitDto> visits = store.mapper().visits(store.visits().findByUserIdOrderByVisitDateDescIdDesc(userId));
		VisitDto recent = visits.isEmpty() ? null : visits.get(0);
		LocalDate today = store.calc().today();
		VisitDto upcoming = visits.stream()
				.filter(visit -> visit.nextReview() != null && visit.nextReview().length() >= 10
						&& !LocalDate.parse(visit.nextReview().substring(0, 10)).isBefore(today))
				.min(Comparator.comparing(VisitDto::nextReview))
				.orElse(null);
		Integer upcomingDays = upcoming == null ? null : store.calc().daysUntil(upcoming.nextReview());
		return new HealthOverviewDto(
				visits.size(),
				(int) meds.stream().filter(med -> "active".equals(med.getStatus())).count(),
				board.totalCount(),
				board.doneCount(),
				board.completionPct(),
				runningLow,
				out,
				low.size(),
				empty,
				recent,
				upcoming,
				upcomingDays,
				low.stream().limit(5).toList());
	}

	public List<InventoryDto> alerts(String username) {
		return store.inventoryDtos(store.userId(username)).stream()
				.filter(item -> !"ok".equals(item.status()) && Boolean.TRUE.equals(item.active()))
				.toList();
	}
}
