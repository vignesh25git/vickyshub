package com.vickyshub.tax.year;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tax")
public class TaxYearController {

	private final TaxYearService years;

	public TaxYearController(TaxYearService years) {
		this.years = years;
	}

	@GetMapping("/year")
	public TaxYearDto year(Authentication authentication, @RequestParam String fy) {
		return years.year(authentication.getName(), fy);
	}

	@PutMapping("/years/{fy}")
	public TaxYearDto save(Authentication authentication, @PathVariable String fy, @RequestBody TaxYearDto body) {
		return years.saveYear(authentication.getName(), fy, body);
	}

	@DeleteMapping("/years/{fy}")
	public void delete(Authentication authentication, @PathVariable String fy) {
		years.deleteYear(authentication.getName(), fy);
	}
}
