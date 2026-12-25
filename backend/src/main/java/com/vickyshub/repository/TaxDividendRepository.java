package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.TaxDividend;

public interface TaxDividendRepository extends JpaRepository<TaxDividend, Long> {
	java.util.List<TaxDividend> findByYearIdOrderByIdAsc(Long yearId);
	void deleteByUserId(Long userId);
}
