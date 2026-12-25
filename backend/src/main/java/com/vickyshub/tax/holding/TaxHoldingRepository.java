package com.vickyshub.tax.holding;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.tax.holding.TaxHolding;

public interface TaxHoldingRepository extends JpaRepository<TaxHolding, Long> {
	java.util.List<TaxHolding> findByUserIdOrderByBuyDateAscIdAsc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);

	java.util.Optional<TaxHolding> findByUserIdAndCode(Long userId, String code);
}
