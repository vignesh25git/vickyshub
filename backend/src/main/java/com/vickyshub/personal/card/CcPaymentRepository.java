package com.vickyshub.personal.card;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.card.CcPayment;

public interface CcPaymentRepository extends JpaRepository<CcPayment, Long> {
	java.util.List<CcPayment> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	java.util.Optional<CcPayment> findByUserIdAndCode(Long userId, String code);
}

