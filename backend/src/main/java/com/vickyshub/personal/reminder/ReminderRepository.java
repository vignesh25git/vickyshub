package com.vickyshub.personal.reminder;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.reminder.Reminder;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {
	java.util.List<Reminder> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
	java.util.Optional<Reminder> findByUserIdAndCode(Long userId, String code);
}

