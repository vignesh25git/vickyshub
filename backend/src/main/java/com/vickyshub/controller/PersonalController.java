package com.vickyshub.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.service.PersonaService;

import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/personal")
public class PersonalController {

	private final PersonaService persona;

	public PersonalController(PersonaService persona) {
		this.persona = persona;
	}

	@GetMapping
	public Map<String, Object> document(Authentication authentication) {
		return persona.document(authentication.getName());
	}

	@PutMapping
	public Map<String, Object> save(Authentication authentication, @RequestBody JsonNode body) {
		return persona.replaceFromBackup(authentication.getName(), body);
	}

	@GetMapping("/dashboard")
	public Map<String, Object> dashboard(Authentication authentication) {
		return persona.dashboard(authentication.getName());
	}

	@GetMapping("/dues")
	public List<Map<String, Object>> dues(Authentication authentication) {
		return persona.collection(authentication.getName(), "dues");
	}

	@GetMapping("/todos")
	public List<Map<String, Object>> todos(Authentication authentication) {
		return persona.collection(authentication.getName(), "todos");
	}

	@GetMapping("/taxes")
	public List<Map<String, Object>> taxes(Authentication authentication) {
		return persona.collection(authentication.getName(), "taxes");
	}

	@GetMapping("/utilities")
	public List<Map<String, Object>> utilities(Authentication authentication) {
		return persona.collection(authentication.getName(), "utilities");
	}

	@GetMapping("/subscriptions")
	public List<Map<String, Object>> subscriptions(Authentication authentication) {
		return persona.collection(authentication.getName(), "subscriptions");
	}

	@GetMapping("/expenses")
	public List<Map<String, Object>> expenses(Authentication authentication) {
		return persona.collection(authentication.getName(), "expenses");
	}

	@GetMapping("/purchases")
	public List<Map<String, Object>> purchases(Authentication authentication) {
		return persona.collection(authentication.getName(), "purchases");
	}

	@GetMapping("/documents")
	public List<Map<String, Object>> documents(Authentication authentication) {
		return persona.collection(authentication.getName(), "documents");
	}

	@GetMapping("/rentals")
	public List<Map<String, Object>> rentals(Authentication authentication) {
		return persona.collection(authentication.getName(), "rentals");
	}

	@GetMapping("/cards")
	public List<Map<String, Object>> cards(Authentication authentication) {
		return persona.collection(authentication.getName(), "creditCards");
	}

	@GetMapping("/reminders")
	public List<Map<String, Object>> reminders(Authentication authentication) {
		return persona.collection(authentication.getName(), "reminders");
	}

	@GetMapping("/settings")
	public Map<String, Object> settings(Authentication authentication) {
		return persona.settingsView(authentication.getName());
	}

	@GetMapping("/budget")
	public Map<String, Object> budget(Authentication authentication, @RequestParam(required = false) String month) {
		return persona.budget(authentication.getName(), month);
	}

	@GetMapping("/graphs")
	public Map<String, Object> graphs(Authentication authentication, @RequestParam(required = false) String month) {
		return persona.graphs(authentication.getName(), month);
	}

	@PostMapping("/backup")
	public Map<String, Object> backup(Authentication authentication, @RequestBody JsonNode body) {
		return persona.replaceFromBackup(authentication.getName(), body);
	}
}
