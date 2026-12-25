package com.vickyshub.personal.purchase;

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

@RestController
@RequestMapping("/api/personal/purchases")
public class PersonalPurchaseController {

	private final PersonalPurchaseService purchases;

	public PersonalPurchaseController(PersonalPurchaseService purchases) {
		this.purchases = purchases;
	}

	@GetMapping
	public List<PurchaseDto> list(Authentication authentication) {
		return purchases.list(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PurchaseDto create(Authentication authentication, @RequestBody PurchaseDto request) {
		return purchases.create(authentication.getName(), request);
	}

	@PutMapping("/{code}")
	public PurchaseDto update(Authentication authentication, @PathVariable String code, @RequestBody PurchaseDto request) {
		return purchases.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		purchases.delete(authentication.getName(), code);
	}
}
