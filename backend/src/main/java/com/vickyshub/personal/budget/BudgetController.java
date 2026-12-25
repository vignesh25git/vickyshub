package com.vickyshub.personal.budget;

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
@RequestMapping("/api/personal/budgets")
public class BudgetController {

	private final BudgetService budgets;

	public BudgetController(BudgetService budgets) {
		this.budgets = budgets;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public BudgetDto create(Authentication authentication, @RequestBody BudgetDto request) {
		return budgets.create(authentication.getName(), request);
	}

	@PutMapping("/{code}")
	public BudgetDto update(Authentication authentication, @PathVariable String code, @RequestBody BudgetDto request) {
		return budgets.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		budgets.delete(authentication.getName(), code);
	}
}
