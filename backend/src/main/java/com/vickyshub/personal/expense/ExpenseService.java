package com.vickyshub.personal.expense;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.personal.common.PersonalApply;
import com.vickyshub.personal.common.PersonalStore;

@Service
public class ExpenseService {

	private final PersonalStore store;
	private final PersonalApply apply;

	public ExpenseService(PersonalStore store, PersonalApply apply) {
		this.store = store;
		this.apply = apply;
	}

	public List<ExpenseDto> list(String username) {
		return store.document(username).expenses();
	}

	@Transactional
	public ExpenseDto create(String username, ExpenseDto dto) {
		if (dto == null || dto.date() == null || dto.date().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Expense date is required");
		}
		Expense row = new Expense();
		row.setUserId(store.userId(username));
		row.setCode(store.mapper().code(dto.id()));
		apply.expense(row, dto);
		return store.mapper().toExpense(store.expenses.save(row));
	}

	@Transactional
	public ExpenseDto update(String username, String code, ExpenseDto dto) {
		if (dto == null || dto.date() == null || dto.date().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Expense date is required");
		}
		Expense row = store.expenses.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Expense"));
		apply.expense(row, dto);
		return store.mapper().toExpense(store.expenses.save(row));
	}

	@Transactional
	public void delete(String username, String code) {
		store.expenses.delete(store.expenses.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Expense")));
	}
}
