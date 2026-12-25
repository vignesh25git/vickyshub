package com.vickyshub.tax.year;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.tax.year.TaxYear;

public interface TaxYearRepository extends JpaRepository<TaxYear, Long> {
	java.util.List<TaxYear> findByUserIdOrderByFyKeyAsc(Long userId);
	java.util.Optional<TaxYear> findByUserIdAndFyKey(Long userId, String fyKey);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);

	java.util.List<TaxYear> findByUserId(Long userId);
}
