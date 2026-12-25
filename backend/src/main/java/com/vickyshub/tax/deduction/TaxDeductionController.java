package com.vickyshub.tax.deduction;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tax")
public class TaxDeductionController {

	private final TaxDeductionService deductions;

	public TaxDeductionController(TaxDeductionService deductions) {
		this.deductions = deductions;
	}

	@GetMapping("/deductions")
	public TaxDeductionsViewDto deductions(Authentication authentication, @RequestParam String fy) {
		return deductions.deductions(authentication.getName(), fy);
	}

	@PutMapping("/years/{fy}/deductions/{section}/{key}")
	public TaxDeductionDto save(
			Authentication authentication,
			@PathVariable String fy,
			@PathVariable String section,
			@PathVariable String key,
			@RequestBody TaxDeductionDto body) {
		return deductions.saveDeduction(authentication.getName(), fy, section, key, body);
	}
}
