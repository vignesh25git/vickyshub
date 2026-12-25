package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaCcPayment;

public interface PersonaCcPaymentRepository extends JpaRepository<PersonaCcPayment, Long> {
	java.util.List<PersonaCcPayment> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
}
