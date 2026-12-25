package com.vickyshub.health.inventory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.vickyshub.health.calc.HealthCalc;
import com.vickyshub.health.common.HealthStore;
import com.vickyshub.health.medicine.Medicine;
import com.vickyshub.health.schedule.ScheduleLog;

@Service
public class HealthPlannerService {

	private final HealthStore store;

	public HealthPlannerService(HealthStore store) {
		this.store = store;
	}

	public HealthPlannerDto board(String username, String start, Integer days) {
		HealthCalc calc = store.calc();
		LocalDate today = calc.today();
		LocalDate startDay = start == null || start.length() < 10 ? today.plusDays(1) : LocalDate.parse(start.substring(0, 10));
		int duration = days == null || days < 1 ? 30 : days;
		LocalDate end = startDay.plusDays(duration - 1);
		String hint = "From " + startDay + " to " + end + " · " + duration + " days";
		if (startDay.isAfter(today)) {
			hint += " · To buy uses stock left after remaining doses before start";
		}
		Long userId = store.userId(username);
		List<Medicine> meds = store.medicines(userId);
		List<InventoryDto> stock = store.inventoryDtos(userId);
		List<ScheduleLog> logs = store.schedule().findByUserIdOrderByLogDateAscIdAsc(userId);
		List<HealthPlannerRowDto> rows = new ArrayList<>();
		for (Medicine med : meds) {
			if (!"active".equals(med.getStatus())) {
				continue;
			}
			if ("asneeded".equals(med.getFrequency())) {
				BigDecimal inStock = qtyFor(stock, med.getName());
				rows.add(new HealthPlannerRowDto(
						med.getName(), nvl(med.getStrength()), calc.doseUnit(med.getType()),
						null, null, null, inStock, inStock, BigDecimal.ZERO, null, "asneeded", true));
				continue;
			}
			if (calc.slotDose(med, "morning") == null && calc.slotDose(med, "afternoon") == null && calc.slotDose(med, "night") == null) {
				continue;
			}
			int daysDue = 0;
			BigDecimal needed = BigDecimal.ZERO;
			for (int i = 0; i < duration; i++) {
				LocalDate day = startDay.plusDays(i);
				if (!calc.dueOn(med, day)) {
					continue;
				}
				daysDue++;
				needed = needed.add(dayDose(med));
			}
			needed = needed.setScale(2, RoundingMode.HALF_UP);
			BigDecimal inStockNow = qtyFor(stock, med.getName());
			BigDecimal before = dosesBeforeStart(med, startDay, today, logs);
			BigDecimal atStart = inStockNow.subtract(before).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
			BigDecimal toBuy = needed.subtract(atStart).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
			rows.add(new HealthPlannerRowDto(
					med.getName(), nvl(med.getStrength()), calc.doseUnit(med.getType()),
					calc.dailyDose(med), daysDue, needed, inStockNow, atStart, before, toBuy,
					med.getFrequency() == null ? "daily" : med.getFrequency(), false));
		}
		rows.sort(Comparator
				.comparing(HealthPlannerRowDto::occasional)
				.thenComparing((HealthPlannerRowDto row) -> row.toBuy() == null ? BigDecimal.ZERO : row.toBuy(), Comparator.reverseOrder())
				.thenComparing(HealthPlannerRowDto::name, String.CASE_INSENSITIVE_ORDER));
		return new HealthPlannerDto(startDay.toString(), end.toString(), duration, hint, rows);
	}

	private BigDecimal dosesBeforeStart(Medicine med, LocalDate start, LocalDate today, List<ScheduleLog> logs) {
		if (!start.isAfter(today)) {
			return BigDecimal.ZERO;
		}
		BigDecimal used = BigDecimal.ZERO;
		LocalDate day = today;
		while (day.isBefore(start)) {
			if (store.calc().dueOn(med, day)) {
				for (String slot : List.of("morning", "afternoon", "night")) {
					String dose = store.calc().slotDose(med, slot);
					if (dose == null) {
						continue;
					}
					LocalDate check = day;
					boolean done = day.equals(today) && logs.stream().anyMatch(log -> log.getMedicineId().equals(med.getId())
							&& check.equals(log.getLogDate()) && slot.equals(log.getSlot()));
					if (done) {
						continue;
					}
					used = used.add(store.calc().doseAmount(dose));
				}
			}
			day = day.plusDays(1);
		}
		return used.setScale(2, RoundingMode.HALF_UP);
	}

	private BigDecimal dayDose(Medicine med) {
		BigDecimal sum = BigDecimal.ZERO;
		for (String slot : List.of("morning", "afternoon", "night")) {
			String dose = store.calc().slotDose(med, slot);
			if (dose != null) {
				sum = sum.add(store.calc().doseAmount(dose));
			}
		}
		return sum;
	}

	private BigDecimal qtyFor(List<InventoryDto> stock, String name) {
		return stock.stream()
				.filter(item -> item.med() != null && item.med().trim().equalsIgnoreCase(name.trim()))
				.map(InventoryDto::qty)
				.findFirst()
				.orElse(BigDecimal.ZERO);
	}

	private String nvl(String value) {
		return value == null ? "" : value;
	}
}
