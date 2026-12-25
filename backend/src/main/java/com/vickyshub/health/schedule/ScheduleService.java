package com.vickyshub.health.schedule;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.health.calc.HealthCalc;
import com.vickyshub.health.common.HealthStore;
import com.vickyshub.health.document.HealthDocumentDto;
import com.vickyshub.health.inventory.InventoryDto;
import com.vickyshub.health.medicine.Medicine;

@Service
public class ScheduleService {

	private final HealthStore store;

	public ScheduleService(HealthStore store) {
		this.store = store;
	}

	public List<ScheduleDto> list(String username) {
		Long userId = store.userId(username);
		Map<Long, String> codes = store.medicineCodesById(userId);
		return store.schedule().findByUserIdOrderByLogDateAscIdAsc(userId).stream()
				.map(row -> store.mapper().toSchedule(row, codes.get(row.getMedicineId())))
				.toList();
	}

	public HealthScheduleBoardDto board(String username, String date) {
		Long userId = store.userId(username);
		HealthCalc calc = store.calc();
		LocalDate day = date == null || date.length() < 10 ? calc.today() : LocalDate.parse(date.substring(0, 10));
		List<Medicine> meds = store.medicines(userId);
		List<ScheduleLog> logs = store.schedule().findByUserIdOrderByLogDateAscIdAsc(userId);
		List<InventoryDto> stock = store.inventoryDtos(userId);
		List<HealthScheduleItemDto> morning = slotItems(meds, logs, stock, day, "morning");
		List<HealthScheduleItemDto> afternoon = slotItems(meds, logs, stock, day, "afternoon");
		List<HealthScheduleItemDto> night = slotItems(meds, logs, stock, day, "night");
		List<HealthScheduleItemDto> occasional = occasionalItems(meds, logs, stock, day);
		int total = morning.size() + afternoon.size() + night.size();
		int done = (int) morning.stream().filter(HealthScheduleItemDto::done).count()
				+ (int) afternoon.stream().filter(HealthScheduleItemDto::done).count()
				+ (int) night.stream().filter(HealthScheduleItemDto::done).count();
		return new HealthScheduleBoardDto(
				day.toString(),
				morning.size(),
				afternoon.size(),
				night.size(),
				occasional.size(),
				done,
				total,
				calc.completionPct(done, total),
				day.equals(calc.today()),
				morning,
				afternoon,
				night,
				occasional);
	}

	@Transactional
	public HealthDocumentDto toggle(String username, String date, String medId, String slot) {
		Long userId = store.userId(username);
		Medicine med = store.medicineRepo().findByUserIdAndCode(userId, medId).orElse(null);
		if (med == null) {
			return store.document(username);
		}
		LocalDate logDate = LocalDate.parse(date.substring(0, 10));
		var existing = store.schedule().findByUserIdAndMedicineIdAndLogDateAndSlot(userId, med.getId(), logDate, slot);
		BigDecimal amount = store.calc().stockDoseAmount(store.calc().slotDose(med, slot));
		if (existing.isPresent()) {
			store.schedule().delete(existing.get());
			store.adjustStock(userId, med.getName(), amount);
		}
		else {
			saveLog(userId, med.getId(), logDate, slot);
			store.adjustStock(userId, med.getName(), amount.negate());
		}
		return store.document(username);
	}

	@Transactional
	public HealthDocumentDto logAsNeeded(String username, String date, String medId) {
		Long userId = store.userId(username);
		Medicine med = store.medicineRepo().findByUserIdAndCode(userId, medId).orElse(null);
		if (med == null) {
			return store.document(username);
		}
		LocalDate logDate = LocalDate.parse(date.substring(0, 10));
		if (store.schedule().findByUserIdAndMedicineIdAndLogDateAndSlot(userId, med.getId(), logDate, "asneeded").isEmpty()) {
			saveLog(userId, med.getId(), logDate, "asneeded");
			store.adjustStock(userId, med.getName(), BigDecimal.ONE.negate());
		}
		return store.document(username);
	}

	@Transactional
	public HealthDocumentDto undoAsNeeded(String username, String date, String medId) {
		Long userId = store.userId(username);
		Medicine med = store.medicineRepo().findByUserIdAndCode(userId, medId).orElse(null);
		if (med == null) {
			return store.document(username);
		}
		LocalDate logDate = LocalDate.parse(date.substring(0, 10));
		store.schedule().findByUserIdAndMedicineIdAndLogDateAndSlot(userId, med.getId(), logDate, "asneeded").ifPresent(row -> {
			store.schedule().delete(row);
			store.adjustStock(userId, med.getName(), BigDecimal.ONE);
		});
		return store.document(username);
	}

	@Transactional
	public HealthScheduleBoardDto checkAll(String username, String date, String slot) {
		HealthScheduleBoardDto board = board(username, date);
		List<HealthScheduleItemDto> items = switch (slot) {
			case "afternoon" -> board.afternoon();
			case "night" -> board.night();
			default -> board.morning();
		};
		boolean allDone = !items.isEmpty() && items.stream().allMatch(HealthScheduleItemDto::done);
		for (HealthScheduleItemDto item : items) {
			if (allDone && item.done()) {
				toggle(username, board.date(), item.medId(), slot);
			}
			else if (!allDone && !item.done()) {
				toggle(username, board.date(), item.medId(), slot);
			}
		}
		return board(username, board.date());
	}

	@Transactional
	public HealthScheduleBoardDto checkAllDay(String username, String date) {
		HealthScheduleBoardDto board = board(username, date);
		List<HealthScheduleItemDto> items = new ArrayList<>();
		items.addAll(board.morning());
		items.addAll(board.afternoon());
		items.addAll(board.night());
		boolean allDone = !items.isEmpty() && items.stream().allMatch(HealthScheduleItemDto::done);
		for (HealthScheduleItemDto item : items) {
			if ((allDone && item.done()) || (!allDone && !item.done())) {
				toggle(username, board.date(), item.medId(), item.slot());
			}
		}
		return board(username, board.date());
	}

	@Transactional
	public List<ScheduleDto> replace(String username, List<ScheduleDto> list) {
		Long userId = store.userId(username);
		store.schedule().deleteByUserId(userId);
		Map<String, Long> ids = store.medicineCodes(userId);
		if (list != null) {
			for (ScheduleDto dto : list) {
				if (dto == null || dto.medId() == null || dto.date() == null || dto.slot() == null || !ids.containsKey(dto.medId())) {
					continue;
				}
				ScheduleLog row = new ScheduleLog();
				row.setUserId(userId);
				row.setMedicineId(ids.get(dto.medId()));
				row.setLogDate(LocalDate.parse(dto.date().substring(0, 10)));
				row.setSlot(dto.slot());
				row.setDose(dto.dose() == null || dto.dose().isBlank() ? null : dto.dose());
				row.setTakenAt(instant(dto.time()));
				store.schedule().save(row);
			}
		}
		return list(username);
	}

	private List<HealthScheduleItemDto> slotItems(
			List<Medicine> meds, List<ScheduleLog> logs, List<InventoryDto> stock, LocalDate day, String slot) {
		List<HealthScheduleItemDto> items = new ArrayList<>();
		for (Medicine med : meds) {
			if (!"active".equals(med.getStatus()) || "asneeded".equals(med.getFrequency()) || !store.calc().dueOn(med, day)) {
				continue;
			}
			String dose = store.calc().slotDose(med, slot);
			if (dose == null) {
				continue;
			}
			boolean done = logs.stream().anyMatch(log -> log.getMedicineId().equals(med.getId())
					&& day.equals(log.getLogDate()) && slot.equals(log.getSlot()));
			items.add(item(med, slot, dose, done, 0, stock));
		}
		return items;
	}

	private List<HealthScheduleItemDto> occasionalItems(
			List<Medicine> meds, List<ScheduleLog> logs, List<InventoryDto> stock, LocalDate day) {
		List<HealthScheduleItemDto> items = new ArrayList<>();
		for (Medicine med : meds) {
			if (!"active".equals(med.getStatus()) || !"asneeded".equals(med.getFrequency()) || !store.calc().dueOn(med, day)) {
				continue;
			}
			int count = (int) logs.stream().filter(log -> log.getMedicineId().equals(med.getId())
					&& day.equals(log.getLogDate()) && "asneeded".equals(log.getSlot())).count();
			items.add(item(med, "asneeded", "", count > 0, count, stock));
		}
		return items;
	}

	private HealthScheduleItemDto item(Medicine med, String slot, String dose, boolean done, int asNeededCount, List<InventoryDto> stock) {
		InventoryDto item = stock.stream()
				.filter(row -> row.med() != null && row.med().trim().equalsIgnoreCase(med.getName().trim()))
				.findFirst()
				.orElse(null);
		String unit = store.calc().doseUnit(med.getType());
		String doseLabel = dose == null || dose.isBlank() ? "" : (dose.matches("[-+]?[0-9]*\\.?[0-9]+") ? dose + " " + unit : dose);
		String stockStatus = item == null ? "na" : item.status();
		String stockQty = item == null ? "" : item.qty().stripTrailingZeros().toPlainString();
		String stockLabel = item == null ? "Stock: —" : ("out".equals(item.status()) ? "Out" : "low".equals(item.status()) ? "Low" : "Left") + ": " + stockQty;
		return new HealthScheduleItemDto(
				med.getCode(), med.getName(), nvl(med.getStrength()), nvl(med.getType()), nvl(med.getTiming()),
				nvl(med.getFrequency()), slot, nvl(dose), doseLabel, done, asNeededCount, stockStatus, stockQty, stockLabel);
	}

	private void saveLog(Long userId, Long medicineId, LocalDate logDate, String slot) {
		ScheduleLog row = new ScheduleLog();
		row.setUserId(userId);
		row.setMedicineId(medicineId);
		row.setLogDate(logDate);
		row.setSlot(slot);
		row.setTakenAt(Instant.now());
		store.schedule().save(row);
	}

	private Instant instant(String value) {
		if (value == null || value.isBlank()) {
			return Instant.now();
		}
		try {
			return Instant.parse(value);
		}
		catch (RuntimeException ex) {
			return Instant.now();
		}
	}

	private String nvl(String value) {
		return value == null ? "" : value;
	}
}
