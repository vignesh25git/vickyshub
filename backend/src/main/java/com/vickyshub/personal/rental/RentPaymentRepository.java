package com.vickyshub.personal.rental;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.rental.RentPayment;

public interface RentPaymentRepository extends JpaRepository<RentPayment, Long> {
	java.util.List<RentPayment> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	java.util.Optional<RentPayment> findByUserIdAndCode(Long userId, String code);
}

