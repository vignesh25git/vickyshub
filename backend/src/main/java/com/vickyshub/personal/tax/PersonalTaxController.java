package com.vickyshub.personal.tax;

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
@RequestMapping("/api/personal/taxes")
public class PersonalTaxController {

	private final PersonalTaxService taxes;

	public PersonalTaxController(PersonalTaxService taxes) {
		this.taxes = taxes;
	}

	@GetMapping
	public List<TaxDto> list(Authentication authentication) {
		return taxes.list(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TaxDto create(Authentication authentication, @RequestBody TaxDto request) {
		return taxes.create(authentication.getName(), request);
	}

	@PutMapping("/{code}")
	public TaxDto update(Authentication authentication, @PathVariable String code, @RequestBody TaxDto request) {
		return taxes.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		taxes.delete(authentication.getName(), code);
	}
}
