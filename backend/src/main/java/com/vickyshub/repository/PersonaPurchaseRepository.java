package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaPurchase;

public interface PersonaPurchaseRepository extends JpaRepository<PersonaPurchase, Long> {
	java.util.List<PersonaPurchase> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
