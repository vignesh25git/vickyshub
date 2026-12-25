package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaPaymentMode;

public interface PersonaPaymentModeRepository extends JpaRepository<PersonaPaymentMode, Long> {
	java.util.List<PersonaPaymentMode> findByUserIdOrderBySortOrderAscIdAsc(Long userId);
	void deleteByUserId(Long userId);
}
