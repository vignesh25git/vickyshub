package com.vickyshub.health.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.health.backup.HealthBackupRequest;
import com.vickyshub.health.dashboard.HealthDashboardDto;
import com.vickyshub.health.document.HealthDocumentDto;
import com.vickyshub.health.document.HealthKeysDto;
import com.vickyshub.health.inventory.InventoryDto;
import com.vickyshub.health.inventory.InventoryItem;
import com.vickyshub.health.inventory.InventoryRepository;
import com.vickyshub.health.medicine.Medicine;
import com.vickyshub.health.medicine.MedicineDto;
import com.vickyshub.health.medicine.MedicineRepository;
import com.vickyshub.health.schedule.ScheduleDto;
import com.vickyshub.health.schedule.ScheduleLog;
import com.vickyshub.health.schedule.ScheduleLogRepository;
import com.vickyshub.health.visit.Visit;
import com.vickyshub.health.visit.VisitDto;
import com.vickyshub.health.visit.VisitRepository;
import com.vickyshub.health.vital.Vital;
import com.vickyshub.health.vital.VitalDto;
import com.vickyshub.health.vital.VitalRepository;
import com.vickyshub.service.UserService;

@Service
public class HealthService {

	private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

	private final UserService users;
	private final VisitRepository visits;
	private final MedicineRepository medicines;
	private final ScheduleLogRepository schedule;
	private final InventoryRepository inventory;
	private final VitalRepository vitals;
	private final HealthMapper mapper;

	public HealthService(
			UserService users,
			VisitRepository visits,
			MedicineRepository medicines,
			ScheduleLogRepository schedule,
			InventoryRepository inventory,
			VitalRepository vitals,
			HealthMapper mapper) {
		this.users = users;
		this.visits = visits;
		this.medicines = medicines;
		this.schedule = schedule;
		this.inventory = inventory;
		this.vitals = vitals;
		this.mapper = mapper;
	}

	public HealthDocumentDto document(String username) {
		return new HealthDocumentDto(keys(userId(username)));
	}

	public HealthDashboardDto dashboard(String username) {
		Long userId = userId(username);
		List<Medicine> meds = medicines.findByUserIdOrderByNameAscIdAsc(userId);
		List<InventoryDto> stock = inventoryDtos(userId);
		LocalDate today = LocalDate.now(ZONE);
		int due = 0;
		int done = 0;
		List<ScheduleLog> logs = schedule.findByUserIdOrderByLogDateAscIdAsc(userId);
		for (Medicine med : meds) {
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
		int low = (int) stock.stream().filter(item -> !"ok".equals(item.status()) && Boolean.TRUE.equals(item.active())).count();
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

	public List<VisitDto> visits(String username) {
		return mapper.visits(visits.findByUserIdOrderByVisitDateDescIdDesc(userId(username)));
	}

	public List<MedicineDto> medicines(String username) {
		return medicines.findByUserIdOrderByNameAscIdAsc(userId(username)).stream().map(mapper::toMedicine).toList();
	}

	public List<ScheduleDto> schedule(String username) {
		Long userId = userId(username);
		Map<Long, String> codes = medicineCodesById(userId);
		return schedule.findByUserIdOrderByLogDateAscIdAsc(userId).stream()
				.map(row -> mapper.toSchedule(row, codes.get(row.getMedicineId())))
				.toList();
	}

	public List<InventoryDto> inventory(String username) {
		return inventoryDtos(userId(username));
	}

	public List<VitalDto> vitals(String username) {
		return vitals.findByUserIdOrderByReadingDateDescIdDesc(userId(username)).stream().map(mapper::toVital).toList();
	}

	@Transactional
	public VisitDto createVisit(String username, VisitDto dto) {
		requireDate(dto == null ? null : dto.date(), "Visit date is required");
		Visit row = new Visit();
		row.setUserId(userId(username));
		row.setCode(mapper.code(dto.id()));
		mapper.applyVisit(row, dto);
		return mapper.toVisit(visits.save(row));
	}

	@Transactional
	public VisitDto updateVisit(String username, String code, VisitDto dto) {
		requireDate(dto == null ? null : dto.date(), "Visit date is required");
		Visit row = visits.findByUserIdAndCode(userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Visit not found"));
		mapper.applyVisit(row, dto);
		return mapper.toVisit(visits.save(row));
	}

	@Transactional
	public void deleteVisit(String username, String code) {
		Visit row = visits.findByUserIdAndCode(userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Visit not found"));
		visits.delete(row);
	}

	@Transactional
	public MedicineDto createMedicine(String username, MedicineDto dto) {
		if (dto == null || dto.name() == null || dto.name().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Medicine name is required");
		}
		Medicine row = new Medicine();
		row.setUserId(userId(username));
		row.setCode(mapper.code(dto.id()));
		mapper.applyMedicine(row, dto);
		return mapper.toMedicine(medicines.save(row));
	}

	@Transactional
	public MedicineDto updateMedicine(String username, String code, MedicineDto dto) {
		if (dto == null || dto.name() == null || dto.name().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Medicine name is required");
		}
		Medicine row = medicines.findByUserIdAndCode(userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Medicine not found"));
		mapper.applyMedicine(row, dto);
		return mapper.toMedicine(medicines.save(row));
	}

	@Transactional
	public void deleteMedicine(String username, String code) {
		Long userId = userId(username);
		Medicine row = medicines.findByUserIdAndCode(userId, code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Medicine not found"));
		schedule.deleteByMedicineId(row.getId());
		medicines.delete(row);
	}

	@Transactional
	public InventoryDto createInventory(String username, InventoryDto dto) {
		if (dto == null || dto.med() == null || dto.med().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Inventory medicine name is required");
		}
		InventoryItem row = new InventoryItem();
		row.setUserId(userId(username));
		row.setCode(mapper.code(dto.id()));
		mapper.applyInventory(row, dto);
		inventory.save(row);
		return inventoryDtos(row.getUserId()).stream().filter(item -> item.id().equals(row.getCode())).findFirst().orElseThrow();
	}

	@Transactional
	public InventoryDto updateInventory(String username, String code, InventoryDto dto) {
		if (dto == null || dto.med() == null || dto.med().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Inventory medicine name is required");
		}
		InventoryItem row = inventory.findByUserIdAndCode(userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Inventory item not found"));
		mapper.applyInventory(row, dto);
		inventory.save(row);
		return inventoryDtos(row.getUserId()).stream().filter(item -> item.id().equals(row.getCode())).findFirst().orElseThrow();
	}

	@Transactional
	public void deleteInventory(String username, String code) {
		InventoryItem row = inventory.findByUserIdAndCode(userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Inventory item not found"));
		inventory.delete(row);
	}

	@Transactional
	public VitalDto createVital(String username, VitalDto dto) {
		requireDate(dto == null ? null : dto.date(), "Vital date is required");
		Vital row = new Vital();
		row.setUserId(userId(username));
		row.setCode(mapper.code(dto.id()));
		mapper.applyVital(row, dto);
		return mapper.toVital(vitals.save(row));
	}

	@Transactional
	public VitalDto updateVital(String username, String code, VitalDto dto) {
		requireDate(dto == null ? null : dto.date(), "Vital date is required");
		Vital row = vitals.findByUserIdAndCode(userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Vital reading not found"));
		mapper.applyVital(row, dto);
		return mapper.toVital(vitals.save(row));
	}

	@Transactional
	public void deleteVital(String username, String code) {
		Vital row = vitals.findByUserIdAndCode(userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Vital reading not found"));
		vitals.delete(row);
	}

	@Transactional
	public HealthDocumentDto toggleSchedule(String username, String date, String medId, String slot) {
		Long userId = userId(username);
		Medicine med = medicines.findByUserIdAndCode(userId, medId).orElse(null);
		if (med == null) {
			return document(username);
		}
		LocalDate logDate = LocalDate.parse(date.substring(0, 10));
		var existing = schedule.findByUserIdAndMedicineIdAndLogDateAndSlot(userId, med.getId(), logDate, slot);
		BigDecimal amount = doseAmount(slotDose(med, slot));
		if (existing.isPresent()) {
			schedule.delete(existing.get());
			adjustStock(userId, med.getName(), amount);
		}
		else {
			ScheduleLog row = new ScheduleLog();
			row.setUserId(userId);
			row.setMedicineId(med.getId());
			row.setLogDate(logDate);
			row.setSlot(slot);
			row.setTakenAt(Instant.now());
			schedule.save(row);
			adjustStock(userId, med.getName(), amount.negate());
		}
		return document(username);
	}

	@Transactional
	public HealthDocumentDto logAsNeeded(String username, String date, String medId) {
		Long userId = userId(username);
		Medicine med = medicines.findByUserIdAndCode(userId, medId).orElse(null);
		if (med == null) {
			return document(username);
		}
		LocalDate logDate = LocalDate.parse(date.substring(0, 10));
		if (schedule.findByUserIdAndMedicineIdAndLogDateAndSlot(userId, med.getId(), logDate, "asneeded").isEmpty()) {
			ScheduleLog row = new ScheduleLog();
			row.setUserId(userId);
			row.setMedicineId(med.getId());
			row.setLogDate(logDate);
			row.setSlot("asneeded");
			row.setTakenAt(Instant.now());
			schedule.save(row);
			adjustStock(userId, med.getName(), BigDecimal.ONE.negate());
		}
		return document(username);
	}

	@Transactional
	public HealthDocumentDto undoAsNeeded(String username, String date, String medId) {
		Long userId = userId(username);
		Medicine med = medicines.findByUserIdAndCode(userId, medId).orElse(null);
		if (med == null) {
			return document(username);
		}
		LocalDate logDate = LocalDate.parse(date.substring(0, 10));
		schedule.findByUserIdAndMedicineIdAndLogDateAndSlot(userId, med.getId(), logDate, "asneeded").ifPresent(row -> {
			schedule.delete(row);
			adjustStock(userId, med.getName(), BigDecimal.ONE);
		});
		return document(username);
	}

	@Transactional
	public HealthDocumentDto replaceAll(String username, HealthBackupRequest request) {
		HealthKeysDto keys = request == null ? null : request.keys();
		replaceVisits(username, keys == null ? List.of() : keys.visits());
		replaceMedicines(username, keys == null ? List.of() : keys.medicines());
		replaceInventory(username, keys == null ? List.of() : keys.inventory());
		replaceVitals(username, keys == null ? List.of() : keys.vitals());
		replaceSchedule(username, keys == null ? List.of() : keys.schedule());
		return document(username);
	}

	@Transactional
	public List<VisitDto> replaceVisits(String username, List<VisitDto> list) {
		Long userId = userId(username);
		visits.deleteByUserId(userId);
		if (list != null) {
			for (VisitDto dto : list) {
				if (dto == null || dto.date() == null || dto.date().isBlank()) {
					continue;
				}
				createVisit(username, dto);
			}
		}
		return visits(username);
	}

	@Transactional
	public List<MedicineDto> replaceMedicines(String username, List<MedicineDto> list) {
		Long userId = userId(username);
		Map<Long, String> oldCodes = medicineCodesById(userId);
		List<ScheduleLog> existingLogs = schedule.findByUserIdOrderByLogDateAscIdAsc(userId);
		schedule.deleteByUserId(userId);
		medicines.deleteByUserId(userId);
		Map<String, Long> codeToId = new LinkedHashMap<>();
		if (list != null) {
			for (MedicineDto dto : list) {
				if (dto == null || dto.name() == null || dto.name().isBlank()) {
					continue;
				}
				MedicineDto saved = createMedicine(username, dto);
				Medicine row = medicines.findByUserIdAndCode(userId, saved.id()).orElseThrow();
				codeToId.put(row.getCode(), row.getId());
			}
		}
		for (ScheduleLog log : existingLogs) {
			String oldCode = oldCodes.get(log.getMedicineId());
			Long mapped = oldCode == null ? null : codeToId.get(oldCode);
			if (mapped == null) {
				continue;
			}
			ScheduleLog copy = new ScheduleLog();
			copy.setUserId(userId);
			copy.setMedicineId(mapped);
			copy.setLogDate(log.getLogDate());
			copy.setSlot(log.getSlot());
			copy.setDose(log.getDose());
			copy.setTakenAt(log.getTakenAt());
			schedule.save(copy);
		}
		return medicines(username);
	}

	@Transactional
	public List<ScheduleDto> replaceSchedule(String username, List<ScheduleDto> list) {
		Long userId = userId(username);
		schedule.deleteByUserId(userId);
		Map<String, Long> ids = medicineCodes(userId);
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
				row.setDose(blank(dto.dose()));
				row.setTakenAt(instant(dto.time()));
				schedule.save(row);
			}
		}
		return schedule(username);
	}

	@Transactional
	public List<InventoryDto> replaceInventory(String username, List<InventoryDto> list) {
		Long userId = userId(username);
		inventory.deleteByUserId(userId);
		if (list != null) {
			for (InventoryDto dto : list) {
				if (dto == null || dto.med() == null || dto.med().isBlank()) {
					continue;
				}
				createInventory(username, dto);
			}
		}
		return inventory(username);
	}

	@Transactional
	public List<VitalDto> replaceVitals(String username, List<VitalDto> list) {
		Long userId = userId(username);
		vitals.deleteByUserId(userId);
		if (list != null) {
			for (VitalDto dto : list) {
				if (dto == null || dto.date() == null || dto.date().isBlank()) {
					continue;
				}
				createVital(username, dto);
			}
		}
		return vitals(username);
	}

	public boolean hasRows(Long userId) {
		return visits.countByUserId(userId) > 0 || medicines.countByUserId(userId) > 0
				|| inventory.countByUserId(userId) > 0 || vitals.countByUserId(userId) > 0
				|| schedule.countByUserId(userId) > 0;
	}

	private HealthKeysDto keys(Long userId) {
		Map<Long, String> codes = medicineCodesById(userId);
		return new HealthKeysDto(
				mapper.visits(visits.findByUserIdOrderByVisitDateDescIdDesc(userId)),
				medicines.findByUserIdOrderByNameAscIdAsc(userId).stream().map(mapper::toMedicine).toList(),
				schedule.findByUserIdOrderByLogDateAscIdAsc(userId).stream()
						.map(row -> mapper.toSchedule(row, codes.get(row.getMedicineId())))
						.toList(),
				inventoryDtos(userId),
				vitals.findByUserIdOrderByReadingDateDescIdDesc(userId).stream().map(mapper::toVital).toList());
	}

	private List<InventoryDto> inventoryDtos(Long userId) {
		List<Medicine> meds = medicines.findByUserIdOrderByNameAscIdAsc(userId);
		return inventory.findByUserIdOrderByMedicineNameAscIdAsc(userId).stream()
				.map(item -> mapper.toInventory(item, stockStatus(item), runOutDate(item, meds), isActiveItem(item, meds)))
				.toList();
	}

	private String stockStatus(InventoryItem item) {
		if (item.getQty().compareTo(BigDecimal.ZERO) <= 0) {
			return "out";
		}
		if (item.getQty().compareTo(item.getMinQty()) <= 0) {
			return "low";
		}
		return "ok";
	}

	private boolean isActiveItem(InventoryItem item, List<Medicine> meds) {
		return meds.stream().anyMatch(med -> "active".equals(med.getStatus())
				&& med.getName().trim().equalsIgnoreCase(item.getMedicineName().trim()));
	}

	private String runOutDate(InventoryItem item, List<Medicine> meds) {
		if (item.getQty().compareTo(BigDecimal.ZERO) <= 0) {
			return "out";
		}
		Medicine med = meds.stream()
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

	private boolean dueOn(Medicine med, LocalDate date) {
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

	private String slotDose(Medicine med, String slot) {
		return switch (slot) {
			case "morning" -> blank(med.getMorning());
			case "afternoon" -> blank(med.getAfternoon());
			case "night" -> blank(med.getNight());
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
		}
		catch (RuntimeException ex) {
			return BigDecimal.ONE;
		}
	}

	private Map<String, Long> medicineCodes(Long userId) {
		Map<String, Long> ids = new LinkedHashMap<>();
		medicines.findByUserIdOrderByNameAscIdAsc(userId).forEach(med -> ids.put(med.getCode(), med.getId()));
		return ids;
	}

	private Map<Long, String> medicineCodesById(Long userId) {
		Map<Long, String> codes = new LinkedHashMap<>();
		medicines.findByUserIdOrderByNameAscIdAsc(userId).forEach(med -> codes.put(med.getId(), med.getCode()));
		return codes;
	}

	private Long userId(String username) {
		return users.requireByUsername(username).getId();
	}

	private void requireDate(String value, String message) {
		if (value == null || value.length() < 10) {
			throw new ApiException(HttpStatus.BAD_REQUEST, message);
		}
	}

	private String blank(String value) {
		return value == null || value.isBlank() ? null : value;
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
}
