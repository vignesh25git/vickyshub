package com.vickyshub.personal.budget;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.budget.Budget;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
	java.util.List<Budget> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
	java.util.Optional<Budget> findByUserIdAndCode(Long userId, String code);
}

