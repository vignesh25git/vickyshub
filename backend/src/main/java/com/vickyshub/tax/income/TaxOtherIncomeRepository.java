package com.vickyshub.tax.income;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.tax.income.TaxOtherIncome;

public interface TaxOtherIncomeRepository extends JpaRepository<TaxOtherIncome, Long> {
	java.util.List<TaxOtherIncome> findByYearIdOrderBySortOrderAsc(Long yearId);
	void deleteByUserId(Long userId);
	void deleteByYearId(Long yearId);

	java.util.Optional<TaxOtherIncome> findByUserIdAndId(Long userId, Long id);
	java.util.List<TaxOtherIncome> findByUserId(Long userId);
	long countByUserId(Long userId);
}
