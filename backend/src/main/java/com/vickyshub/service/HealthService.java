package com.vickyshub.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.dto.HealthDashboardDto;
import com.vickyshub.entity.HealthInventory;
import com.vickyshub.entity.HealthMedicine;
import com.vickyshub.entity.HealthScheduleLog;
import com.vickyshub.entity.HealthVisit;
import com.vickyshub.entity.HealthVital;
import com.vickyshub.repository.HealthInventoryRepository;
import com.vickyshub.repository.HealthMedicineRepository;
import com.vickyshub.repository.HealthScheduleLogRepository;
import com.vickyshub.repository.HealthVisitRepository;
import com.vickyshub.repository.HealthVitalRepository;

import tools.jackson.databind.JsonNode;

@Service
public class HealthService {

	private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

	private final UserService users;
	private final HealthVisitRepository visits;
	private final HealthMedicineRepository medicines;
	private final HealthScheduleLogRepository schedule;
	private final HealthInventoryRepository inventory;
	private final HealthVitalRepository vitals;

	public HealthService(
			UserService users,
			HealthVisitRepository visits,
			HealthMedicineRepository medicines,
			HealthScheduleLogRepository schedule,
			HealthInventoryRepository inventory,
			HealthVitalRepository vitals) {
		this.users = users;
		this.visits = visits;
		this.medicines = medicines;
		this.schedule = schedule;
		this.inventory = inventory;
		this.vitals = vitals;
	}

	public Map<String, Object> document(String username) {
		Long userId = userId(username);
		Map<String, Object> keys = new LinkedHashMap<>();
		keys.put("mht-visits", visits.findByUserIdOrderByVisitDateDescIdDesc(userId).stream().map(this::visitMap).toList());
		keys.put("mht-medicines", medicines.findByUserIdOrderByNameAscIdAsc(userId).stream().map(this::medicineMap).toList());
		Map<Long, String> codes = new LinkedHashMap<>();
		medicines.findByUserIdOrderByNameAscIdAsc(userId).forEach(med -> codes.put(med.getId(), med.getCode()));
		keys.put("mht-schedule", schedule.findByUserIdOrderByLogDateAscIdAsc(userId).stream().map(row -> scheduleMap(row, codes)).toList());
		keys.put("mht-inventory", inventoryMaps(userId));
		keys.put("mht-vitals", vitals.findByUserIdOrderByReadingDateDescIdDesc(userId).stream().map(this::vitalMap).toList());
		return Map.of("keys", keys);
	}

	public HealthDashboardDto dashboard(String username) {
		Long userId = userId(username);
		List<HealthMedicine> meds = medicines.findByUserIdOrderByNameAscIdAsc(userId);
		List<Map<String, Object>> stock = inventoryMaps(userId);
		LocalDate today = LocalDate.now(ZONE);
		int due = 0;
		int done = 0;
		List<HealthScheduleLog> logs = schedule.findByUserIdOrderByLogDateAscIdAsc(userId);
		for (HealthMedicine med : meds) {
			if (!"active".equals(med.getStatus()) || "asneeded".equals(med.getFrequency()) || !dueOn(med, today)) {
				continue;
			}
			for (String slot : List.of("morning", "afternoon", "night")) {
				if (slotDose(med, slot) == null) {
					continue;
				}
				due += 1;
				boolean taken = logs.stream().anyMatch(log -> log.getMedicineId().equals(med.getId())
						&& today.equals(log.getLogDate()) && slot.equals(log.getSlot()));
				if (taken) {
					done += 1;
				}
			}
		}
		int low = (int) stock.stream().filter(item -> !"ok".equals(item.get("status")) && Boolean.TRUE.equals(item.get("active"))).count();
		boolean empty = visits.countByUserId(userId) == 0 && medicines.countByUserId(userId) == 0
				&& inventory.countByUserId(userId) == 0 && vitals.countByUserId(userId) == 0;
		return new HealthDashboardDto(
				(int) visits.countByUserId(userId),
				(int) meds.stream().filter(m -> "active".equals(m.getStatus())).count(),
				low,
				(int) vitals.countByUserId(userId),
				due,
				done,
				empty);
	}

	public List<Map<String, Object>> inventoryView(String username) {
		return inventoryMaps(userId(username));
	}

	@Transactional
	public Map<String, Object> replaceAll(String username, JsonNode root) {
		migrate(username, root);
		return document(username);
	}

	@Transactional
	public List<Map<String, Object>> replaceVisits(String username, JsonNode list) {
		Long userId = userId(username);
		visits.deleteByUserId(userId);
		if (list != null && list.isArray()) {
			for (JsonNode node : list) {
				if (text(node, "date") == null) {
					continue;
				}
				HealthVisit row = new HealthVisit();
				row.setUserId(userId);
				row.setCode(code(node));
				row.setVisitDate(date(text(node, "date")));
				row.setVisitTime(text(node, "time"));
				row.setHospital(text(node, "hospital"));
				row.setDoctor(text(node, "doctor"));
				row.setSpec(text(node, "spec"));
				row.setReason(text(node, "reason"));
				row.setSymptoms(text(node, "symptoms"));
				row.setDiagnosis(text(node, "diagnosis"));
				row.setBp(text(node, "bp"));
				row.setSugar(text(node, "sugar"));
				row.setWeight(text(node, "weight"));
				row.setTemp(text(node, "temp"));
				row.setO2(text(node, "o2"));
				row.setNotes(text(node, "notes"));
				row.setNextReview(date(text(node, "nextReview")));
				row.setCreatedAt(instant(text(node, "createdAt")));
				visits.save(row);
			}
		}
		return visits.findByUserIdOrderByVisitDateDescIdDesc(userId).stream().map(this::visitMap).toList();
	}

	@Transactional
	public List<Map<String, Object>> replaceMedicines(String username, JsonNode list) {
		Long userId = userId(username);
		Map<Long, String> oldCodes = new LinkedHashMap<>();
		medicines.findByUserIdOrderByNameAscIdAsc(userId).forEach(med -> oldCodes.put(med.getId(), med.getCode()));
		List<HealthScheduleLog> existingLogs = schedule.findByUserIdOrderByLogDateAscIdAsc(userId);
		schedule.deleteByUserId(userId);
		medicines.deleteByUserId(userId);
		Map<String, Long> codeToId = new LinkedHashMap<>();
		if (list != null && list.isArray()) {
			for (JsonNode node : list) {
				if (text(node, "name") == null) {
					continue;
				}
				HealthMedicine row = new HealthMedicine();
				row.setUserId(userId);
				row.setCode(code(node));
				applyMedicine(row, node);
				medicines.save(row);
				codeToId.put(row.getCode(), row.getId());
			}
		}
		for (HealthScheduleLog log : existingLogs) {
			String oldCode = oldCodes.get(log.getMedicineId());
			Long mapped = oldCode == null ? null : codeToId.get(oldCode);
			if (mapped == null) {
				continue;
			}
			HealthScheduleLog copy = new HealthScheduleLog();
			copy.setUserId(userId);
			copy.setMedicineId(mapped);
			copy.setLogDate(log.getLogDate());
			copy.setSlot(log.getSlot());
			copy.setDose(log.getDose());
			copy.setTakenAt(log.getTakenAt());
			schedule.save(copy);
		}
		return medicines.findByUserIdOrderByNameAscIdAsc(userId).stream().map(this::medicineMap).toList();
	}

	@Transactional
	public List<Map<String, Object>> replaceSchedule(String username, JsonNode list) {
		Long userId = userId(username);
		schedule.deleteByUserId(userId);
		Map<String, Long> ids = medicineCodes(userId);
		if (list != null && list.isArray()) {
			for (JsonNode node : list) {
				String medId = text(node, "medId");
				String date = text(node, "date");
				String slot = text(node, "slot");
				if (medId == null || date == null || slot == null || !ids.containsKey(medId)) {
					continue;
				}
				HealthScheduleLog row = new HealthScheduleLog();
				row.setUserId(userId);
				row.setMedicineId(ids.get(medId));
				row.setLogDate(date(date));
				row.setSlot(slot);
				row.setDose(text(node, "dose"));
				row.setTakenAt(instant(text(node, "time")));
				schedule.save(row);
			}
		}
		Map<Long, String> codes = new LinkedHashMap<>();
		medicines.findByUserIdOrderByNameAscIdAsc(userId).forEach(med -> codes.put(med.getId(), med.getCode()));
		return schedule.findByUserIdOrderByLogDateAscIdAsc(userId).stream().map(row -> scheduleMap(row, codes)).toList();
	}

	@Transactional
	public List<Map<String, Object>> replaceInventory(String username, JsonNode list) {
		Long userId = userId(username);
		inventory.deleteByUserId(userId);
		if (list != null && list.isArray()) {
			for (JsonNode node : list) {
				if (text(node, "med") == null) {
					continue;
				}
				HealthInventory row = new HealthInventory();
				row.setUserId(userId);
				row.setCode(code(node));
				row.setMedicineName(text(node, "med"));
				row.setQty(decimal(node, "qty"));
				row.setMinQty(node.has("minQty") ? decimal(node, "minQty") : BigDecimal.valueOf(5));
				row.setUnit(text(node, "unit"));
				row.setPurchaseDate(date(text(node, "purchase")));
				row.setExpiryDate(date(text(node, "expiry")));
				row.setLastUpdated(instant(text(node, "lastUpdated")));
				inventory.save(row);
			}
		}
		return inventoryMaps(userId);
	}

	@Transactional
	public List<Map<String, Object>> replaceVitals(String username, JsonNode list) {
		Long userId = userId(username);
		vitals.deleteByUserId(userId);
		if (list != null && list.isArray()) {
			for (JsonNode node : list) {
				if (text(node, "date") == null) {
					continue;
				}
				HealthVital row = new HealthVital();
				row.setUserId(userId);
				row.setCode(code(node));
				row.setReadingDate(date(text(node, "date")));
				row.setReadingTime(text(node, "time"));
				row.setBp(text(node, "bp"));
				row.setSugar(text(node, "sugar"));
				row.setSpo2(text(node, "spo2"));
				row.setTemp(text(node, "temp"));
				row.setPulse(text(node, "pulse"));
				row.setComment(text(node, "comment"));
				row.setCreatedAt(instant(text(node, "createdAt")));
				vitals.save(row);
			}
		}
		return vitals.findByUserIdOrderByReadingDateDescIdDesc(userId).stream().map(this::vitalMap).toList();
	}

	@Transactional
	public Map<String, Object> toggleSchedule(String username, String date, String medId, String slot) {
		Long userId = userId(username);
		HealthMedicine med = medicines.findByUserIdOrderByNameAscIdAsc(userId).stream()
				.filter(row -> medId.equals(row.getCode()))
				.findFirst()
				.orElse(null);
		Long medicineId = med == null ? null : med.getId();
		if (med == null) {
			return document(username);
		}
		LocalDate logDate = date(date);
		var existing = schedule.findByUserIdAndMedicineIdAndLogDateAndSlot(userId, medicineId, logDate, slot);
		BigDecimal amount = doseAmount(slotDose(med, slot));
		if (existing.isPresent()) {
			schedule.delete(existing.get());
			adjustStock(userId, med.getName(), amount);
		} else {
			HealthScheduleLog row = new HealthScheduleLog();
			row.setUserId(userId);
			row.setMedicineId(medicineId);
			row.setLogDate(logDate);
			row.setSlot(slot);
			row.setTakenAt(Instant.now());
			schedule.save(row);
			adjustStock(userId, med.getName(), amount.negate());
		}
		return document(username);
	}

	public boolean hasRows(Long userId) {
		return visits.countByUserId(userId) > 0 || medicines.countByUserId(userId) > 0
				|| inventory.countByUserId(userId) > 0 || vitals.countByUserId(userId) > 0
				|| schedule.countByUserId(userId) > 0;
	}

	@Transactional
	public void migrate(String username, JsonNode root) {
		JsonNode keys = root != null && root.has("keys") ? root.get("keys") : root;
		if (keys == null) {
			return;
		}
		replaceVisits(username, keys.get("mht-visits"));
		Map<String, Long> medIds = new LinkedHashMap<>();
		Long userId = userId(username);
		schedule.deleteByUserId(userId);
		medicines.deleteByUserId(userId);
		JsonNode meds = keys.get("mht-medicines");
		if (meds != null && meds.isArray()) {
			for (JsonNode node : meds) {
				if (text(node, "name") == null) {
					continue;
				}
				HealthMedicine row = new HealthMedicine();
				row.setUserId(userId);
				row.setCode(code(node));
				applyMedicine(row, node);
				medicines.save(row);
				medIds.put(row.getCode(), row.getId());
			}
		}
		replaceInventory(username, keys.get("mht-inventory"));
		replaceVitals(username, keys.get("mht-vitals"));
		JsonNode logs = keys.get("mht-schedule");
		if (logs != null && logs.isArray()) {
			for (JsonNode node : logs) {
				Long medicineId = medIds.get(text(node, "medId"));
				if (medicineId == null || text(node, "date") == null || text(node, "slot") == null) {
					continue;
				}
				HealthScheduleLog row = new HealthScheduleLog();
				row.setUserId(userId);
				row.setMedicineId(medicineId);
				row.setLogDate(date(text(node, "date")));
				row.setSlot(text(node, "slot"));
				row.setDose(text(node, "dose"));
				row.setTakenAt(instant(text(node, "time")));
				schedule.save(row);
			}
		}
	}

	private void applyMedicine(HealthMedicine row, JsonNode node) {
		row.setName(text(node, "name"));
		row.setStrength(text(node, "strength"));
		row.setType(text(node, "type"));
		row.setPurpose(text(node, "purpose"));
		row.setMorning(text(node, "morning"));
		row.setAfternoon(text(node, "afternoon"));
		row.setNight(text(node, "night"));
		row.setTiming(text(node, "timing"));
		row.setFrequency(text(node, "frequency") == null ? "daily" : text(node, "frequency"));
		row.setStartDate(date(text(node, "start")));
		row.setEndDate(date(text(node, "end")));
		row.setPrescribedBy(text(node, "prescribedBy"));
		row.setRemarks(text(node, "remarks"));
		row.setStatus(text(node, "status") == null ? "active" : text(node, "status"));
		row.setUpdatedAt(instant(text(node, "updatedAt")));
	}

	private List<Map<String, Object>> inventoryMaps(Long userId) {
		List<HealthMedicine> meds = medicines.findByUserIdOrderByNameAscIdAsc(userId);
		List<Map<String, Object>> rows = new ArrayList<>();
		for (HealthInventory item : inventory.findByUserIdOrderByMedicineNameAscIdAsc(userId)) {
			Map<String, Object> map = new LinkedHashMap<>();
			map.put("id", item.getCode());
			map.put("med", item.getMedicineName());
			map.put("qty", item.getQty());
			map.put("minQty", item.getMinQty());
			map.put("unit", item.getUnit());
			map.put("purchase", item.getPurchaseDate() == null ? "" : item.getPurchaseDate().toString());
			map.put("expiry", item.getExpiryDate() == null ? "" : item.getExpiryDate().toString());
			map.put("lastUpdated", item.getLastUpdated() == null ? "" : item.getLastUpdated().toString());
			map.put("status", stockStatus(item));
			map.put("runOutDate", runOutDate(item, meds));
			map.put("active", isActiveItem(item, meds));
			rows.add(map);
		}
		return rows;
	}

	private String stockStatus(HealthInventory item) {
		if (item.getQty().compareTo(BigDecimal.ZERO) <= 0) {
			return "out";
		}
		if (item.getQty().compareTo(item.getMinQty()) <= 0) {
			return "low";
		}
		return "ok";
	}

	private boolean isActiveItem(HealthInventory item, List<HealthMedicine> meds) {
		return meds.stream().anyMatch(med -> "active".equals(med.getStatus())
				&& med.getName().trim().equalsIgnoreCase(item.getMedicineName().trim()));
	}

	private String runOutDate(HealthInventory item, List<HealthMedicine> meds) {
		if (item.getQty().compareTo(BigDecimal.ZERO) <= 0) {
			return "out";
		}
		HealthMedicine med = meds.stream()
				.filter(row -> row.getName().trim().equalsIgnoreCase(item.getMedicineName().trim()))
				.findFirst()
				.orElse(null);
		if (med == null || "asneeded".equals(med.getFrequency())) {
			return null;
		}
		BigDecimal daily = doseAmount(med.getMorning()).add(doseAmount(med.getAfternoon())).add(doseAmount(med.getNight()));
		if (med.getMorning() == null && med.getAfternoon() == null && med.getNight() == null) {
			return null;
		}
		if (daily.compareTo(BigDecimal.ZERO) <= 0) {
			return null;
		}
		BigDecimal remaining = item.getQty();
		LocalDate day = LocalDate.now(ZONE);
		for (int i = 0; i < 3650; i++) {
			if (med.getEndDate() != null && day.isAfter(med.getEndDate())) {
				return null;
			}
			if (dueOn(med, day)) {
				remaining = remaining.subtract(daily).setScale(2, RoundingMode.HALF_UP);
				if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
					return day.toString();
				}
			}
			day = day.plusDays(1);
		}
		return null;
	}

	private boolean dueOn(HealthMedicine med, LocalDate date) {
		if (med.getStartDate() != null && date.isBefore(med.getStartDate())) {
			return false;
		}
		if (med.getEndDate() != null && date.isAfter(med.getEndDate())) {
			return false;
		}
		String freq = med.getFrequency() == null ? "daily" : med.getFrequency();
		if ("alternate".equals(freq)) {
			LocalDate ref = med.getStartDate() == null ? LocalDate.of(2024, 1, 1) : med.getStartDate();
			return (date.toEpochDay() - ref.toEpochDay()) % 2 == 0;
		}
		return true;
	}

	private void adjustStock(Long userId, String medName, BigDecimal delta) {
		inventory.findByUserIdOrderByMedicineNameAscIdAsc(userId).stream()
				.filter(item -> item.getMedicineName().trim().equalsIgnoreCase(medName.trim()))
				.findFirst()
				.ifPresent(item -> {
					BigDecimal next = item.getQty().add(delta).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
					item.setQty(next);
					item.setLastUpdated(Instant.now());
					inventory.save(item);
				});
	}

	private Map<String, Object> visitMap(HealthVisit row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("date", str(row.getVisitDate()));
		map.put("time", nvl(row.getVisitTime()));
		map.put("hospital", nvl(row.getHospital()));
		map.put("doctor", nvl(row.getDoctor()));
		map.put("spec", nvl(row.getSpec()));
		map.put("reason", nvl(row.getReason()));
		map.put("symptoms", nvl(row.getSymptoms()));
		map.put("diagnosis", nvl(row.getDiagnosis()));
		map.put("bp", nvl(row.getBp()));
		map.put("sugar", nvl(row.getSugar()));
		map.put("weight", nvl(row.getWeight()));
		map.put("temp", nvl(row.getTemp()));
		map.put("o2", nvl(row.getO2()));
		map.put("notes", nvl(row.getNotes()));
		map.put("nextReview", str(row.getNextReview()));
		map.put("createdAt", row.getCreatedAt() == null ? "" : row.getCreatedAt().toString());
		return map;
	}

	private Map<String, Object> medicineMap(HealthMedicine row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("name", nvl(row.getName()));
		map.put("strength", nvl(row.getStrength()));
		map.put("type", nvl(row.getType()));
		map.put("purpose", nvl(row.getPurpose()));
		map.put("morning", nvl(row.getMorning()));
		map.put("afternoon", nvl(row.getAfternoon()));
		map.put("night", nvl(row.getNight()));
		map.put("timing", nvl(row.getTiming()));
		map.put("frequency", nvl(row.getFrequency()));
		map.put("start", str(row.getStartDate()));
		map.put("end", str(row.getEndDate()));
		map.put("prescribedBy", nvl(row.getPrescribedBy()));
		map.put("remarks", nvl(row.getRemarks()));
		map.put("status", nvl(row.getStatus()));
		map.put("updatedAt", row.getUpdatedAt() == null ? "" : row.getUpdatedAt().toString());
		return map;
	}

	private Map<String, Object> scheduleMap(HealthScheduleLog row, Map<Long, String> codes) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("date", str(row.getLogDate()));
		map.put("medId", codes.getOrDefault(row.getMedicineId(), ""));
		map.put("slot", row.getSlot());
		map.put("dose", nvl(row.getDose()));
		map.put("time", row.getTakenAt() == null ? "" : row.getTakenAt().toString());
		return map;
	}

	private Map<String, Object> vitalMap(HealthVital row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("date", str(row.getReadingDate()));
		map.put("time", nvl(row.getReadingTime()));
		map.put("bp", nvl(row.getBp()));
		map.put("sugar", nvl(row.getSugar()));
		map.put("spo2", nvl(row.getSpo2()));
		map.put("temp", nvl(row.getTemp()));
		map.put("pulse", nvl(row.getPulse()));
		map.put("comment", nvl(row.getComment()));
		map.put("createdAt", row.getCreatedAt() == null ? "" : row.getCreatedAt().toString());
		return map;
	}

	private String slotDose(HealthMedicine med, String slot) {
		return switch (slot) {
			case "morning" -> blankToNull(med.getMorning());
			case "afternoon" -> blankToNull(med.getAfternoon());
			case "night" -> blankToNull(med.getNight());
			default -> null;
		};
	}

	private BigDecimal doseAmount(String val) {
		if (val == null || val.isBlank()) {
			return BigDecimal.ZERO;
		}
		try {
			if (val.contains("/")) {
				String[] parts = val.split("/");
				return new BigDecimal(parts[0].trim()).divide(new BigDecimal(parts[1].trim()), 2, RoundingMode.HALF_UP);
			}
			BigDecimal n = new BigDecimal(val.trim());
			return n.compareTo(BigDecimal.ZERO) > 0 ? n : BigDecimal.ONE;
		} catch (Exception ex) {
			return BigDecimal.ONE;
		}
	}

	private Map<String, Long> medicineCodes(Long userId) {
		Map<String, Long> ids = new LinkedHashMap<>();
		medicines.findByUserIdOrderByNameAscIdAsc(userId).forEach(med -> ids.put(med.getCode(), med.getId()));
		return ids;
	}

	private String code(JsonNode node) {
		String value = text(node, "id");
		return value == null ? Long.toString(System.nanoTime(), 36) : value;
	}

	private Long userId(String username) {
		return users.requireByUsername(username).getId();
	}

	private String text(JsonNode node, String field) {
		if (node == null || !node.has(field) || node.get(field).isNull()) {
			return null;
		}
		String value = node.get(field).asText();
		return value == null || value.isBlank() ? null : value;
	}

	private LocalDate date(String value) {
		if (value == null || value.length() < 10) {
			return null;
		}
		return LocalDate.parse(value.substring(0, 10));
	}

	private Instant instant(String value) {
		if (value == null || value.isBlank()) {
			return Instant.now();
		}
		try {
			return Instant.parse(value);
		} catch (Exception ex) {
			return Instant.now();
		}
	}

	private BigDecimal decimal(JsonNode node, String field) {
		if (node == null || !node.has(field) || node.get(field).isNull()) {
			return BigDecimal.ZERO;
		}
		return node.get(field).decimalValue();
	}

	private String str(LocalDate date) {
		return date == null ? "" : date.toString();
	}

	private String nvl(String value) {
		return value == null ? "" : value;
	}

	private String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value;
	}
}
