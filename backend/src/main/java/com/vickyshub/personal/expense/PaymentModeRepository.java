package com.vickyshub.personal.expense;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.expense.PaymentMode;

public interface PaymentModeRepository extends JpaRepository<PaymentMode, Long> {
	java.util.List<PaymentMode> findByUserIdOrderBySortOrderAscIdAsc(Long userId);
	void deleteByUserId(Long userId);
}
