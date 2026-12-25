package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaReminder;

public interface PersonaReminderRepository extends JpaRepository<PersonaReminder, Long> {
	java.util.List<PersonaReminder> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
