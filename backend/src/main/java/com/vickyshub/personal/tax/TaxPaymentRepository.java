package com.vickyshub.personal.tax;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.tax.TaxPayment;

public interface TaxPaymentRepository extends JpaRepository<TaxPayment, Long> {
	java.util.List<TaxPayment> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
	java.util.Optional<TaxPayment> findByUserIdAndCode(Long userId, String code);
}

