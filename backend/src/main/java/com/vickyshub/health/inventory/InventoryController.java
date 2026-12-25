package com.vickyshub.health.inventory;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.health.dashboard.HealthDashboardService;

@RestController
@RequestMapping("/api/mothers-health")
public class InventoryController {

	private final InventoryService inventory;
	private final HealthPlannerService planner;
	private final HealthDashboardService dashboard;

	public InventoryController(InventoryService inventory, HealthPlannerService planner, HealthDashboardService dashboard) {
		this.inventory = inventory;
		this.planner = planner;
		this.dashboard = dashboard;
	}

	@GetMapping("/inventory")
	public List<InventoryDto> list(Authentication authentication) {
		return inventory.list(authentication.getName());
	}

	@GetMapping("/planner")
	public HealthPlannerDto planner(
			Authentication authentication,
			@RequestParam(required = false) String start,
			@RequestParam(required = false) Integer days) {
		return planner.board(authentication.getName(), start, days);
	}

	@GetMapping("/alerts")
	public List<InventoryDto> alerts(Authentication authentication) {
		return dashboard.alerts(authentication.getName());
	}

	@PostMapping("/inventory")
	@ResponseStatus(HttpStatus.CREATED)
	public InventoryDto create(Authentication authentication, @RequestBody InventoryDto request) {
		return inventory.create(authentication.getName(), request);
	}

	@PutMapping("/inventory/{code}")
	public InventoryDto update(Authentication authentication, @PathVariable String code, @RequestBody InventoryDto request) {
		return inventory.update(authentication.getName(), code, request);
	}

	@PostMapping("/inventory/{code}/adjust")
	public InventoryDto adjust(Authentication authentication, @PathVariable String code, @RequestBody InventoryAdjustRequest request) {
		return inventory.adjust(authentication.getName(), code, request == null || request.delta() == null ? java.math.BigDecimal.ZERO : request.delta());
	}

	@DeleteMapping("/inventory/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		inventory.delete(authentication.getName(), code);
	}
}
