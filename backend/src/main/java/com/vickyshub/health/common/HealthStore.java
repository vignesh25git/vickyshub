package com.vickyshub.health.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.vickyshub.health.calc.HealthCalc;
import com.vickyshub.health.document.HealthDocumentDto;
import com.vickyshub.health.document.HealthKeysDto;
import com.vickyshub.health.inventory.InventoryDto;
import com.vickyshub.health.inventory.InventoryItem;
import com.vickyshub.health.inventory.InventoryRepository;
import com.vickyshub.health.medicine.Medicine;
import com.vickyshub.health.medicine.MedicineRepository;
import com.vickyshub.health.schedule.ScheduleLogRepository;
import com.vickyshub.health.visit.VisitRepository;
import com.vickyshub.health.vital.VitalRepository;
import com.vickyshub.service.UserService;

@Service
public class HealthStore {

	private final UserService users;
	private final VisitRepository visits;
	private final MedicineRepository medicines;
	private final ScheduleLogRepository schedule;
	private final InventoryRepository inventory;
	private final VitalRepository vitals;
	private final HealthMapper mapper;
	private final HealthCalc calc;

	public HealthStore(
			UserService users,
			VisitRepository visits,
			MedicineRepository medicines,
			ScheduleLogRepository schedule,
			InventoryRepository inventory,
			VitalRepository vitals,
			HealthMapper mapper,
			HealthCalc calc) {
		this.users = users;
		this.visits = visits;
		this.medicines = medicines;
		this.schedule = schedule;
		this.inventory = inventory;
		this.vitals = vitals;
		this.mapper = mapper;
		this.calc = calc;
	}

	public Long userId(String username) {
		return users.requireByUsername(username).getId();
	}

	public HealthDocumentDto document(String username) {
		return new HealthDocumentDto(keys(userId(username)));
	}

	public HealthKeysDto keys(Long userId) {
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

	public List<InventoryDto> inventoryDtos(Long userId) {
		List<Medicine> meds = medicines.findByUserIdOrderByNameAscIdAsc(userId);
		return inventory.findByUserIdOrderByMedicineNameAscIdAsc(userId).stream()
				.map(item -> mapper.toInventory(item, calc.stockStatus(item), calc.runOutDate(item, meds), calc.isActiveItem(item, meds)))
				.toList();
	}

	public List<Medicine> medicines(Long userId) {
		return medicines.findByUserIdOrderByNameAscIdAsc(userId);
	}

	public Map<String, Long> medicineCodes(Long userId) {
		Map<String, Long> ids = new LinkedHashMap<>();
		medicines.findByUserIdOrderByNameAscIdAsc(userId).forEach(med -> ids.put(med.getCode(), med.getId()));
		return ids;
	}

	public Map<Long, String> medicineCodesById(Long userId) {
		Map<Long, String> codes = new LinkedHashMap<>();
		medicines.findByUserIdOrderByNameAscIdAsc(userId).forEach(med -> codes.put(med.getId(), med.getCode()));
		return codes;
	}

	public void adjustStock(Long userId, String medName, BigDecimal delta) {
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

	public boolean hasRows(Long userId) {
		return visits.countByUserId(userId) > 0 || medicines.countByUserId(userId) > 0
				|| inventory.countByUserId(userId) > 0 || vitals.countByUserId(userId) > 0
				|| schedule.countByUserId(userId) > 0;
	}

	public VisitRepository visits() {
		return visits;
	}

	public MedicineRepository medicineRepo() {
		return medicines;
	}

	public ScheduleLogRepository schedule() {
		return schedule;
	}

	public InventoryRepository inventory() {
		return inventory;
	}

	public VitalRepository vitals() {
		return vitals;
	}

	public HealthMapper mapper() {
		return mapper;
	}

	public HealthCalc calc() {
		return calc;
	}
}
