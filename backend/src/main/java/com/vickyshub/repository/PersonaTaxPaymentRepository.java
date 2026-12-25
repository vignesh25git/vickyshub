package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaTaxPayment;

public interface PersonaTaxPaymentRepository extends JpaRepository<PersonaTaxPayment, Long> {
	java.util.List<PersonaTaxPayment> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
