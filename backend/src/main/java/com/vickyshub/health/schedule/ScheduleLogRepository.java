package com.vickyshub.health.schedule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.health.schedule.ScheduleLog;

public interface ScheduleLogRepository extends JpaRepository<ScheduleLog, Long> {
	List<ScheduleLog> findByUserIdOrderByLogDateAscIdAsc(Long userId);
	Optional<ScheduleLog> findByUserIdAndMedicineIdAndLogDateAndSlot(Long userId, Long medicineId, LocalDate logDate, String slot);
	void deleteByUserId(Long userId);
	void deleteByMedicineId(Long medicineId);
	long countByUserId(Long userId);
}
