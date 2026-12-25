package com.vickyshub.tax.income;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tax")
public class TaxOtherIncomeController {

	private final TaxOtherIncomeService otherIncome;

	public TaxOtherIncomeController(TaxOtherIncomeService otherIncome) {
		this.otherIncome = otherIncome;
	}

	@GetMapping("/other-income")
	public List<TaxOtherIncomeDto> otherIncome(Authentication authentication, @RequestParam String fy) {
		return otherIncome.otherIncome(authentication.getName(), fy);
	}

	@PostMapping("/years/{fy}/other-income")
	@ResponseStatus(HttpStatus.CREATED)
	public TaxOtherIncomeDto create(Authentication authentication, @PathVariable String fy, @RequestBody TaxOtherIncomeDto body) {
		return otherIncome.createOther(authentication.getName(), fy, body);
	}

	@PutMapping("/other-income/{id}")
	public TaxOtherIncomeDto update(Authentication authentication, @PathVariable Long id, @RequestBody TaxOtherIncomeDto body) {
		return otherIncome.updateOther(authentication.getName(), id, body);
	}

	@DeleteMapping("/other-income/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable Long id) {
		otherIncome.deleteOther(authentication.getName(), id);
	}
}
