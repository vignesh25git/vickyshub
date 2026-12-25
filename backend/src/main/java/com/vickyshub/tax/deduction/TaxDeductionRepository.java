package com.vickyshub.tax.deduction;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.tax.deduction.TaxDeduction;

public interface TaxDeductionRepository extends JpaRepository<TaxDeduction, Long> {
	java.util.List<TaxDeduction> findByYearIdOrderByIdAsc(Long yearId);
	void deleteByUserId(Long userId);
	void deleteByYearId(Long yearId);

	java.util.Optional<TaxDeduction> findByYearIdAndSectionAndItemKey(Long yearId, String section, String itemKey);
	long countByUserId(Long userId);
}
