package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.TaxAdvancePayment;

public interface TaxAdvancePaymentRepository extends JpaRepository<TaxAdvancePayment, Long> {
	java.util.List<TaxAdvancePayment> findByYearIdOrderBySortOrderAsc(Long yearId);
	void deleteByUserId(Long userId);
}
