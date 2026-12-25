package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaSubscriptionFamily;

public interface PersonaSubscriptionFamilyRepository extends JpaRepository<PersonaSubscriptionFamily, Long> {
	java.util.List<PersonaSubscriptionFamily> findByUserIdOrderByIdAsc(Long userId);
	void deleteByUserId(Long userId);
}
