package com.vickyshub.personal.expense;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.expense.ExpenseSubcategory;

public interface ExpenseSubcategoryRepository extends JpaRepository<ExpenseSubcategory, Long> {
	java.util.List<ExpenseSubcategory> findByUserIdOrderBySortOrderAscIdAsc(Long userId);
	void deleteByUserId(Long userId);
}
