package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaSubscription;

public interface PersonaSubscriptionRepository extends JpaRepository<PersonaSubscription, Long> {
	java.util.List<PersonaSubscription> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
