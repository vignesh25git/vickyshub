package com.vickyshub.grocery.purchase;

import java.time.LocalDate;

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

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/grocery")
public class PurchaseController {

	private final PurchaseService purchases;

	public PurchaseController(PurchaseService purchases) {
		this.purchases = purchases;
	}

	@GetMapping("/purchases")
	public PurchaseListResponse purchases(
			Authentication authentication,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return purchases.list(authentication.getName(), date);
	}

	@PostMapping("/purchases")
	@ResponseStatus(HttpStatus.CREATED)
	public PurchaseResponse create(Authentication authentication, @Valid @RequestBody PurchaseRequest request) {
		return purchases.create(authentication.getName(), request);
	}

	@PutMapping("/purchases/{id}")
	public PurchaseResponse update(
			Authentication authentication,
			@PathVariable Long id,
			@Valid @RequestBody PurchaseRequest request) {
		return purchases.update(authentication.getName(), id, request);
	}

	@DeleteMapping("/purchases/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable Long id) {
		purchases.delete(authentication.getName(), id);
	}
}
