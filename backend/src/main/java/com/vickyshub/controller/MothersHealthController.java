package com.vickyshub.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.dto.HealthDashboardDto;
import com.vickyshub.service.HealthService;

import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/mothers-health")
public class MothersHealthController {

	private final HealthService health;

	public MothersHealthController(HealthService health) {
		this.health = health;
	}

	@GetMapping
	public Map<String, Object> document(Authentication authentication) {
		return health.document(authentication.getName());
	}

	@GetMapping("/dashboard")
	public HealthDashboardDto dashboard(Authentication authentication) {
		return health.dashboard(authentication.getName());
	}

	@GetMapping("/inventory")
	public List<Map<String, Object>> inventory(Authentication authentication) {
		return health.inventoryView(authentication.getName());
	}

	@PutMapping("/visits")
	public List<Map<String, Object>> visits(Authentication authentication, @RequestBody JsonNode body) {
		return health.replaceVisits(authentication.getName(), body);
	}

	@PutMapping("/medicines")
	public List<Map<String, Object>> medicines(Authentication authentication, @RequestBody JsonNode body) {
		return health.replaceMedicines(authentication.getName(), body);
	}

	@PutMapping("/schedule")
	public List<Map<String, Object>> schedule(Authentication authentication, @RequestBody JsonNode body) {
		return health.replaceSchedule(authentication.getName(), body);
	}

	@PutMapping("/inventory")
	public List<Map<String, Object>> saveInventory(Authentication authentication, @RequestBody JsonNode body) {
		return health.replaceInventory(authentication.getName(), body);
	}

	@PutMapping("/vitals")
	public List<Map<String, Object>> vitals(Authentication authentication, @RequestBody JsonNode body) {
		return health.replaceVitals(authentication.getName(), body);
	}

	@PostMapping("/schedule/toggle")
	public Map<String, Object> toggle(Authentication authentication, @RequestBody JsonNode body) {
		return health.toggleSchedule(
				authentication.getName(),
				body.path("date").asText(),
				body.path("medId").asText(),
				body.path("slot").asText());
	}

	@PostMapping("/backup")
	public Map<String, Object> backup(Authentication authentication, @RequestBody JsonNode body) {
		return health.replaceAll(authentication.getName(), body);
	}
}
