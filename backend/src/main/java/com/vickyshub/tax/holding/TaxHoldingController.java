package com.vickyshub.tax.holding;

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
@RequestMapping("/api/tax/holdings")
public class TaxHoldingController {

	private final TaxHoldingService holdings;

	public TaxHoldingController(TaxHoldingService holdings) {
		this.holdings = holdings;
	}

	@GetMapping
	public List<TaxHoldingDto> holdings(Authentication authentication) {
		return holdings.holdings(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TaxHoldingDto create(Authentication authentication, @RequestBody TaxHoldingDto body) {
		return holdings.createHolding(authentication.getName(), body);
	}

	@PutMapping("/{code}")
	public TaxHoldingDto update(Authentication authentication, @PathVariable String code, @RequestBody TaxHoldingDto body) {
		return holdings.updateHolding(authentication.getName(), code, body);
	}

	@DeleteMapping("/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		holdings.deleteHolding(authentication.getName(), code);
	}
}
