package com.vickyshub.tax.dividend;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.tax.dividend.TaxDividend;

public interface TaxDividendRepository extends JpaRepository<TaxDividend, Long> {
	java.util.List<TaxDividend> findByYearIdOrderByIdAsc(Long yearId);
	void deleteByUserId(Long userId);
	void deleteByYearId(Long yearId);

	java.util.Optional<TaxDividend> findByUserIdAndId(Long userId, Long id);
	java.util.List<TaxDividend> findByUserId(Long userId);
	long countByUserId(Long userId);
}
