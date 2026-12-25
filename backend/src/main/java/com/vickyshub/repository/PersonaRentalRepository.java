package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaRental;

public interface PersonaRentalRepository extends JpaRepository<PersonaRental, Long> {
	java.util.List<PersonaRental> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
