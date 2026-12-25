package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaUtilityBill;

public interface PersonaUtilityBillRepository extends JpaRepository<PersonaUtilityBill, Long> {
	java.util.List<PersonaUtilityBill> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
