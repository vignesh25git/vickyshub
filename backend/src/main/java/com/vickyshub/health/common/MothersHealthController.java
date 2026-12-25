package com.vickyshub.health.common;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.health.backup.HealthBackupRequest;
import com.vickyshub.health.dashboard.HealthDashboardDto;
import com.vickyshub.health.document.HealthDocumentDto;
import com.vickyshub.health.inventory.InventoryDto;
import com.vickyshub.health.medicine.MedicineDto;
import com.vickyshub.health.schedule.ScheduleDto;
import com.vickyshub.health.schedule.ScheduleToggleRequest;
import com.vickyshub.health.visit.VisitDto;
import com.vickyshub.health.vital.VitalDto;

@RestController
@RequestMapping("/api/mothers-health")
public class MothersHealthController {

	private final HealthService health;

	public MothersHealthController(HealthService health) {
		this.health = health;
	}

	@GetMapping
	public HealthDocumentDto document(Authentication authentication) {
		return health.document(authentication.getName());
	}

	@GetMapping("/dashboard")
	public HealthDashboardDto dashboard(Authentication authentication) {
		return health.dashboard(authentication.getName());
	}

	@GetMapping("/visits")
	public List<VisitDto> visits(Authentication authentication) {
		return health.visits(authentication.getName());
	}

	@PostMapping("/visits")
	@ResponseStatus(HttpStatus.CREATED)
	public VisitDto createVisit(Authentication authentication, @RequestBody VisitDto request) {
		return health.createVisit(authentication.getName(), request);
	}

	@PutMapping("/visits/{code}")
	public VisitDto updateVisit(Authentication authentication, @PathVariable String code, @RequestBody VisitDto request) {
		return health.updateVisit(authentication.getName(), code, request);
	}

	@DeleteMapping("/visits/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteVisit(Authentication authentication, @PathVariable String code) {
		health.deleteVisit(authentication.getName(), code);
	}

	@GetMapping("/medicines")
	public List<MedicineDto> medicines(Authentication authentication) {
		return health.medicines(authentication.getName());
	}

	@PostMapping("/medicines")
	@ResponseStatus(HttpStatus.CREATED)
	public MedicineDto createMedicine(Authentication authentication, @RequestBody MedicineDto request) {
		return health.createMedicine(authentication.getName(), request);
	}

	@PutMapping("/medicines/{code}")
	public MedicineDto updateMedicine(Authentication authentication, @PathVariable String code, @RequestBody MedicineDto request) {
		return health.updateMedicine(authentication.getName(), code, request);
	}

	@DeleteMapping("/medicines/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteMedicine(Authentication authentication, @PathVariable String code) {
		health.deleteMedicine(authentication.getName(), code);
	}

	@GetMapping("/schedule")
	public List<ScheduleDto> schedule(Authentication authentication) {
		return health.schedule(authentication.getName());
	}

	@PostMapping("/schedule/toggle")
	public HealthDocumentDto toggle(Authentication authentication, @RequestBody ScheduleToggleRequest request) {
		return health.toggleSchedule(authentication.getName(), request.date(), request.medId(), request.slot());
	}

	@PostMapping("/schedule/as-needed")
	public HealthDocumentDto logAsNeeded(Authentication authentication, @RequestBody ScheduleToggleRequest request) {
		return health.logAsNeeded(authentication.getName(), request.date(), request.medId());
	}

	@PostMapping("/schedule/as-needed/undo")
	public HealthDocumentDto undoAsNeeded(Authentication authentication, @RequestBody ScheduleToggleRequest request) {
		return health.undoAsNeeded(authentication.getName(), request.date(), request.medId());
	}

	@GetMapping("/inventory")
	public List<InventoryDto> inventory(Authentication authentication) {
		return health.inventory(authentication.getName());
	}

	@PostMapping("/inventory")
	@ResponseStatus(HttpStatus.CREATED)
	public InventoryDto createInventory(Authentication authentication, @RequestBody InventoryDto request) {
		return health.createInventory(authentication.getName(), request);
	}

	@PutMapping("/inventory/{code}")
	public InventoryDto updateInventory(Authentication authentication, @PathVariable String code, @RequestBody InventoryDto request) {
		return health.updateInventory(authentication.getName(), code, request);
	}

	@DeleteMapping("/inventory/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteInventory(Authentication authentication, @PathVariable String code) {
		health.deleteInventory(authentication.getName(), code);
	}

	@GetMapping("/vitals")
	public List<VitalDto> vitals(Authentication authentication) {
		return health.vitals(authentication.getName());
	}

	@PostMapping("/vitals")
	@ResponseStatus(HttpStatus.CREATED)
	public VitalDto createVital(Authentication authentication, @RequestBody VitalDto request) {
		return health.createVital(authentication.getName(), request);
	}

	@PutMapping("/vitals/{code}")
	public VitalDto updateVital(Authentication authentication, @PathVariable String code, @RequestBody VitalDto request) {
		return health.updateVital(authentication.getName(), code, request);
	}

	@DeleteMapping("/vitals/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteVital(Authentication authentication, @PathVariable String code) {
		health.deleteVital(authentication.getName(), code);
	}

	@GetMapping("/export")
	public HealthDocumentDto export(Authentication authentication) {
		return health.document(authentication.getName());
	}

	@PostMapping("/backup")
	public HealthDocumentDto backup(Authentication authentication, @RequestBody HealthBackupRequest request) {
		return health.replaceAll(authentication.getName(), request);
	}
}
