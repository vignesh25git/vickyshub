package com.vickyshub.health.common;

import java.util.List;

import org.springframework.stereotype.Service;

import com.vickyshub.health.backup.HealthBackupRequest;
import com.vickyshub.health.backup.HealthBackupService;
import com.vickyshub.health.dashboard.HealthDashboardDto;
import com.vickyshub.health.dashboard.HealthDashboardService;
import com.vickyshub.health.document.HealthDocumentDto;
import com.vickyshub.health.inventory.InventoryDto;
import com.vickyshub.health.inventory.InventoryService;
import com.vickyshub.health.medicine.MedicineDto;
import com.vickyshub.health.medicine.MedicineService;
import com.vickyshub.health.schedule.ScheduleDto;
import com.vickyshub.health.schedule.ScheduleService;
import com.vickyshub.health.visit.VisitDto;
import com.vickyshub.health.visit.VisitService;
import com.vickyshub.health.vital.VitalDto;
import com.vickyshub.health.vital.VitalService;

@Service
public class HealthService {

	private final HealthStore store;
	private final HealthDashboardService dashboard;
	private final VisitService visits;
	private final MedicineService medicines;
	private final ScheduleService schedule;
	private final InventoryService inventory;
	private final VitalService vitals;
	private final HealthBackupService backups;

	public HealthService(
			HealthStore store,
			HealthDashboardService dashboard,
			VisitService visits,
			MedicineService medicines,
			ScheduleService schedule,
			InventoryService inventory,
			VitalService vitals,
			HealthBackupService backups) {
		this.store = store;
		this.dashboard = dashboard;
		this.visits = visits;
		this.medicines = medicines;
		this.schedule = schedule;
		this.inventory = inventory;
		this.vitals = vitals;
		this.backups = backups;
	}

	public HealthDocumentDto document(String username) {
		return store.document(username);
	}

	public HealthDashboardDto dashboard(String username) {
		return dashboard.dashboard(username);
	}

	public List<VisitDto> visits(String username) {
		return visits.list(username);
	}

	public List<MedicineDto> medicines(String username) {
		return medicines.list(username);
	}

	public List<ScheduleDto> schedule(String username) {
		return schedule.list(username);
	}

	public List<InventoryDto> inventory(String username) {
		return inventory.list(username);
	}

	public List<VitalDto> vitals(String username) {
		return vitals.list(username);
	}

	public VisitDto createVisit(String username, VisitDto dto) {
		return visits.create(username, dto);
	}

	public VisitDto updateVisit(String username, String code, VisitDto dto) {
		return visits.update(username, code, dto);
	}

	public void deleteVisit(String username, String code) {
		visits.delete(username, code);
	}

	public MedicineDto createMedicine(String username, MedicineDto dto) {
		return medicines.create(username, dto);
	}

	public MedicineDto updateMedicine(String username, String code, MedicineDto dto) {
		return medicines.update(username, code, dto);
	}

	public void deleteMedicine(String username, String code) {
		medicines.delete(username, code);
	}

	public InventoryDto createInventory(String username, InventoryDto dto) {
		return inventory.create(username, dto);
	}

	public InventoryDto updateInventory(String username, String code, InventoryDto dto) {
		return inventory.update(username, code, dto);
	}

	public void deleteInventory(String username, String code) {
		inventory.delete(username, code);
	}

	public VitalDto createVital(String username, VitalDto dto) {
		return vitals.create(username, dto);
	}

	public VitalDto updateVital(String username, String code, VitalDto dto) {
		return vitals.update(username, code, dto);
	}

	public void deleteVital(String username, String code) {
		vitals.delete(username, code);
	}

	public HealthDocumentDto toggleSchedule(String username, String date, String medId, String slot) {
		return schedule.toggle(username, date, medId, slot);
	}

	public HealthDocumentDto logAsNeeded(String username, String date, String medId) {
		return schedule.logAsNeeded(username, date, medId);
	}

	public HealthDocumentDto undoAsNeeded(String username, String date, String medId) {
		return schedule.undoAsNeeded(username, date, medId);
	}

	public HealthDocumentDto replaceAll(String username, HealthBackupRequest request) {
		return backups.replaceAll(username, request);
	}

	public boolean hasRows(Long userId) {
		return store.hasRows(userId);
	}
}
