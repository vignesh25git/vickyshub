package com.vickyshub.personal.expense;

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
@RequestMapping("/api/personal/expenses")
public class ExpenseController {

	private final ExpenseService expenses;

	public ExpenseController(ExpenseService expenses) {
		this.expenses = expenses;
	}

	@GetMapping
	public List<ExpenseDto> list(Authentication authentication) {
		return expenses.list(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ExpenseDto create(Authentication authentication, @RequestBody ExpenseDto request) {
		return expenses.create(authentication.getName(), request);
	}

	@PutMapping("/{code}")
	public ExpenseDto update(Authentication authentication, @PathVariable String code, @RequestBody ExpenseDto request) {
		return expenses.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		expenses.delete(authentication.getName(), code);
	}
}
