package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaExpense;

public interface PersonaExpenseRepository extends JpaRepository<PersonaExpense, Long> {
	java.util.List<PersonaExpense> findByUserIdOrderByExpenseDateDescIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
