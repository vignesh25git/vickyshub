package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaUtilityFamily;

public interface PersonaUtilityFamilyRepository extends JpaRepository<PersonaUtilityFamily, Long> {
	java.util.List<PersonaUtilityFamily> findByUserIdOrderByIdAsc(Long userId);
	void deleteByUserId(Long userId);
}
