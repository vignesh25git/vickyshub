package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.TaxDeduction;

public interface TaxDeductionRepository extends JpaRepository<TaxDeduction, Long> {
	java.util.List<TaxDeduction> findByYearIdOrderByIdAsc(Long yearId);
	void deleteByUserId(Long userId);
}
