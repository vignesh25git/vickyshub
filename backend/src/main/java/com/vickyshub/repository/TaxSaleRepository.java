package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.TaxSale;

public interface TaxSaleRepository extends JpaRepository<TaxSale, Long> {
	java.util.List<TaxSale> findByYearIdOrderByIdAsc(Long yearId);
	void deleteByUserId(Long userId);
}
