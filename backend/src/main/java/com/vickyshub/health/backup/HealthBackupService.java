package com.vickyshub.health.backup;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.health.common.HealthStore;
import com.vickyshub.health.document.HealthDocumentDto;
import com.vickyshub.health.document.HealthKeysDto;
import com.vickyshub.health.inventory.InventoryService;
import com.vickyshub.health.medicine.MedicineService;
import com.vickyshub.health.schedule.ScheduleService;
import com.vickyshub.health.visit.VisitService;
import com.vickyshub.health.vital.VitalService;

@Service
public class HealthBackupService {

	private final HealthStore store;
	private final VisitService visits;
	private final MedicineService medicines;
	private final InventoryService inventory;
	private final VitalService vitals;
	private final ScheduleService schedule;

	public HealthBackupService(
			HealthStore store,
			VisitService visits,
			MedicineService medicines,
			InventoryService inventory,
			VitalService vitals,
			ScheduleService schedule) {
		this.store = store;
		this.visits = visits;
		this.medicines = medicines;
		this.inventory = inventory;
		this.vitals = vitals;
		this.schedule = schedule;
	}

	public HealthDocumentDto export(String username) {
		return store.document(username);
	}

	@Transactional
	public HealthDocumentDto replaceAll(String username, HealthBackupRequest request) {
		HealthKeysDto keys = request == null ? null : request.keys();
		visits.replace(username, keys == null ? java.util.List.of() : keys.visits());
		medicines.replace(username, keys == null ? java.util.List.of() : keys.medicines());
		inventory.replace(username, keys == null ? java.util.List.of() : keys.inventory());
		vitals.replace(username, keys == null ? java.util.List.of() : keys.vitals());
		schedule.replace(username, keys == null ? java.util.List.of() : keys.schedule());
		return store.document(username);
	}
}
