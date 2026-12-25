package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.TaxMonthEarning;

public interface TaxMonthEarningRepository extends JpaRepository<TaxMonthEarning, Long> {
	java.util.List<TaxMonthEarning> findByYearIdOrderByMonthIndexAsc(Long yearId);
	void deleteByUserId(Long userId);
}
