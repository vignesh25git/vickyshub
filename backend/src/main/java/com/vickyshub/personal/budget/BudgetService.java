package com.vickyshub.personal.budget;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.personal.common.PersonalApply;
import com.vickyshub.personal.common.PersonalStore;

@Service
public class BudgetService {

	private final PersonalStore store;
	private final PersonalApply apply;

	public BudgetService(PersonalStore store, PersonalApply apply) {
		this.store = store;
		this.apply = apply;
	}

	@Transactional
	public BudgetDto create(String username, BudgetDto dto) {
		Budget row = new Budget();
		row.setUserId(store.userId(username));
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.budget(row, dto);
		return store.mapper().toBudget(store.budgets.save(row));
	}

	@Transactional
	public BudgetDto update(String username, String code, BudgetDto dto) {
		Budget row = store.budgets.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Budget"));
		apply.budget(row, dto);
		return store.mapper().toBudget(store.budgets.save(row));
	}

	@Transactional
	public void delete(String username, String code) {
		store.budgets.delete(store.budgets.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Budget")));
	}
}
