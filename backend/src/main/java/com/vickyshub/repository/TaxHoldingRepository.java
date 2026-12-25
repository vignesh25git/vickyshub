package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.TaxHolding;

public interface TaxHoldingRepository extends JpaRepository<TaxHolding, Long> {
	java.util.List<TaxHolding> findByUserIdOrderByBuyDateAscIdAsc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
