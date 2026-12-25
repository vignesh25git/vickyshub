package com.vickyshub.tax.advance;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.tax.advance.TaxAdvancePayment;

public interface TaxAdvancePaymentRepository extends JpaRepository<TaxAdvancePayment, Long> {
	java.util.List<TaxAdvancePayment> findByYearIdOrderBySortOrderAsc(Long yearId);
	void deleteByUserId(Long userId);
	void deleteByYearId(Long yearId);

	java.util.Optional<TaxAdvancePayment> findByUserIdAndId(Long userId, Long id);
	java.util.List<TaxAdvancePayment> findByUserId(Long userId);
	long countByUserId(Long userId);
}
