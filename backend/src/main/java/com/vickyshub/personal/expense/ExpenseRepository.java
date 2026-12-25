package com.vickyshub.personal.expense;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.expense.Expense;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
	java.util.List<Expense> findByUserIdOrderByExpenseDateDescIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
	java.util.Optional<Expense> findByUserIdAndCode(Long userId, String code);
}

