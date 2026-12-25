package com.vickyshub.personal.expense;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.expense.ExpenseCategory;

public interface ExpenseCategoryRepository extends JpaRepository<ExpenseCategory, Long> {
	java.util.List<ExpenseCategory> findByUserIdOrderBySortOrderAscIdAsc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
