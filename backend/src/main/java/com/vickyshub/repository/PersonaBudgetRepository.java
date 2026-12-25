package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaBudget;

public interface PersonaBudgetRepository extends JpaRepository<PersonaBudget, Long> {
	java.util.List<PersonaBudget> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
