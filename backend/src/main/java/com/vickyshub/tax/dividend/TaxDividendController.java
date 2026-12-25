package com.vickyshub.tax.dividend;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tax")
public class TaxDividendController {

	private final TaxDividendService dividends;

	public TaxDividendController(TaxDividendService dividends) {
		this.dividends = dividends;
	}

	@PostMapping("/years/{fy}/dividends")
	@ResponseStatus(HttpStatus.CREATED)
	public TaxDividendDto create(Authentication authentication, @PathVariable String fy, @RequestBody TaxDividendDto body) {
		return dividends.createDividend(authentication.getName(), fy, body);
	}

	@PutMapping("/dividends/{id}")
	public TaxDividendDto update(Authentication authentication, @PathVariable Long id, @RequestBody TaxDividendDto body) {
		return dividends.updateDividend(authentication.getName(), id, body);
	}

	@DeleteMapping("/dividends/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable Long id) {
		dividends.deleteDividend(authentication.getName(), id);
	}
}
