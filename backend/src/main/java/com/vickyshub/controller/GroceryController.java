package com.vickyshub.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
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

import com.vickyshub.dto.GroceryBackupRequest;
import com.vickyshub.dto.GroceryCorrectionResponse;
import com.vickyshub.dto.GroceryDashboardResponse;
import com.vickyshub.dto.GroceryDateDetailResponse;
import com.vickyshub.dto.GroceryDateTotalsResponse;
import com.vickyshub.dto.GroceryImportResponse;
import com.vickyshub.dto.GroceryItemHistoryResponse;
import com.vickyshub.dto.GroceryOkRequest;
import com.vickyshub.dto.GroceryPurchaseListResponse;
import com.vickyshub.dto.GroceryPurchaseRequest;
import com.vickyshub.dto.GroceryPurchaseResponse;
import com.vickyshub.service.GroceryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/grocery")
public class GroceryController {

	private final GroceryService grocery;

	public GroceryController(GroceryService grocery) {
		this.grocery = grocery;
	}

	@GetMapping("/dashboard")
	public GroceryDashboardResponse dashboard(Authentication authentication) {
		return grocery.dashboard(authentication.getName());
	}

	@GetMapping("/purchases")
	public GroceryPurchaseListResponse purchases(
			Authentication authentication,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return grocery.list(authentication.getName(), date);
	}

	@PostMapping("/purchases")
	@ResponseStatus(HttpStatus.CREATED)
	public GroceryPurchaseResponse create(Authentication authentication, @Valid @RequestBody GroceryPurchaseRequest request) {
		return grocery.create(authentication.getName(), request);
	}

	@PutMapping("/purchases/{id}")
	public GroceryPurchaseResponse update(
			Authentication authentication,
			@PathVariable Long id,
			@Valid @RequestBody GroceryPurchaseRequest request) {
		return grocery.update(authentication.getName(), id, request);
	}

	@DeleteMapping("/purchases/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable Long id) {
		grocery.delete(authentication.getName(), id);
	}

	@GetMapping("/items")
	public List<String> items(Authentication authentication) {
		return grocery.itemNames(authentication.getName());
	}

	@GetMapping("/items/history")
	public GroceryItemHistoryResponse history(Authentication authentication, @RequestParam String name) {
		return grocery.history(authentication.getName(), name);
	}

	@GetMapping("/dates")
	public GroceryDateTotalsResponse dates(Authentication authentication) {
		return grocery.dateTotals(authentication.getName());
	}

	@GetMapping("/dates/{date}")
	public GroceryDateDetailResponse dateDetail(
			Authentication authentication,
			@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return grocery.dateDetail(authentication.getName(), date);
	}

	@GetMapping("/corrections")
	public GroceryCorrectionResponse corrections(Authentication authentication) {
		return grocery.corrections(authentication.getName());
	}

	@PostMapping("/corrections/ok")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void markOk(Authentication authentication, @Valid @RequestBody GroceryOkRequest request) {
		grocery.markOk(authentication.getName(), request.names());
	}

	@DeleteMapping("/corrections/ok")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void clearOk(Authentication authentication) {
		grocery.clearOk(authentication.getName());
	}

	@PostMapping("/import")
	public GroceryImportResponse importBill(Authentication authentication, @RequestBody List<GroceryPurchaseRequest> purchases) {
		return grocery.importPurchases(authentication.getName(), purchases, true);
	}

	@PostMapping("/backup")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void loadBackup(Authentication authentication, @RequestBody GroceryBackupRequest request) {
		grocery.replaceFromBackup(
				authentication.getName(),
				request.purchases() == null ? List.of() : request.purchases(),
				request.okPairs());
	}
}
