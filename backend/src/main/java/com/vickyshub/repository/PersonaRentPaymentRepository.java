package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaRentPayment;

public interface PersonaRentPaymentRepository extends JpaRepository<PersonaRentPayment, Long> {
	java.util.List<PersonaRentPayment> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
}
