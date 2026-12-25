package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaSubscriptionRenewal;

public interface PersonaSubscriptionRenewalRepository extends JpaRepository<PersonaSubscriptionRenewal, Long> {
	java.util.List<PersonaSubscriptionRenewal> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
}
