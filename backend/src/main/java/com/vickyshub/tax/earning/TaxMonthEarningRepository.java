package com.vickyshub.tax.earning;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.tax.earning.TaxMonthEarning;

public interface TaxMonthEarningRepository extends JpaRepository<TaxMonthEarning, Long> {
	java.util.List<TaxMonthEarning> findByYearIdOrderByMonthIndexAsc(Long yearId);
	void deleteByUserId(Long userId);
	void deleteByYearId(Long yearId);

	java.util.Optional<TaxMonthEarning> findByYearIdAndMonthIndex(Long yearId, int monthIndex);
	java.util.List<TaxMonthEarning> findByUserId(Long userId);
	long countByUserId(Long userId);
}
