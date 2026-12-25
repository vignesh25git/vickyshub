package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaExpenseCategory;

public interface PersonaExpenseCategoryRepository extends JpaRepository<PersonaExpenseCategory, Long> {
	java.util.List<PersonaExpenseCategory> findByUserIdOrderBySortOrderAscIdAsc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
