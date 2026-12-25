package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.TaxOtherIncome;

public interface TaxOtherIncomeRepository extends JpaRepository<TaxOtherIncome, Long> {
	java.util.List<TaxOtherIncome> findByYearIdOrderBySortOrderAsc(Long yearId);
	void deleteByUserId(Long userId);
}
