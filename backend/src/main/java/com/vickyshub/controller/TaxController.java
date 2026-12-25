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

import com.vickyshub.service.TaxService;

import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/tax")
public class TaxController {

	private final TaxService tax;

	public TaxController(TaxService tax) {
		this.tax = tax;
	}

	@GetMapping
	public Map<String, Object> document(Authentication authentication) {
		return tax.document(authentication.getName());
	}

	@PutMapping
	public Map<String, Object> save(Authentication authentication, @RequestBody JsonNode body) {
		return tax.replaceFromBackup(authentication.getName(), body);
	}

	@GetMapping("/dashboard")
	public Map<String, Object> dashboard(Authentication authentication) {
		return tax.dashboard(authentication.getName());
	}

	@GetMapping("/compute")
	public Map<String, Object> compute(Authentication authentication, @RequestParam(required = false) String fy) {
		return tax.compute(authentication.getName(), fy);
	}

	@GetMapping("/year")
	public Map<String, Object> year(Authentication authentication, @RequestParam String fy) {
		return tax.year(authentication.getName(), fy);
	}

	@GetMapping("/earnings")
	public List<Map<String, Object>> earnings(Authentication authentication, @RequestParam String fy) {
		return list(tax.year(authentication.getName(), fy).get("months"));
	}

	@GetMapping("/deductions")
	public Map<String, Object> deductions(Authentication authentication, @RequestParam String fy) {
		Map<String, Object> year = tax.year(authentication.getName(), fy);
		return Map.of("c80", year.getOrDefault("c80", Map.of()), "via", year.getOrDefault("via", Map.of()), "ccd", year.getOrDefault("ccd", Map.of()));
	}

	@GetMapping("/properties")
	public List<Map<String, Object>> properties(Authentication authentication, @RequestParam String fy) {
		return list(tax.year(authentication.getName(), fy).get("props"));
	}

	@GetMapping("/advance")
	public List<Map<String, Object>> advance(Authentication authentication, @RequestParam String fy) {
		return list(tax.year(authentication.getName(), fy).get("advance"));
	}

	@GetMapping("/holdings")
	public List<Map<String, Object>> holdings(Authentication authentication) {
		return tax.holdings(authentication.getName());
	}

	@GetMapping("/sales")
	public List<Map<String, Object>> sales(Authentication authentication, @RequestParam String fy) {
		return list(tax.year(authentication.getName(), fy).get("sales"));
	}

	@GetMapping("/other-income")
	public List<Map<String, Object>> otherIncome(Authentication authentication, @RequestParam String fy) {
		return list(tax.year(authentication.getName(), fy).get("otherIncome"));
	}

	@PostMapping("/backup")
	public Map<String, Object> backup(Authentication authentication, @RequestBody JsonNode body) {
		return tax.replaceFromBackup(authentication.getName(), body);
	}

	@SuppressWarnings("unchecked")
	private List<Map<String, Object>> list(Object value) {
		return value instanceof List<?> list ? (List<Map<String, Object>>) list : List.of();
	}
}
