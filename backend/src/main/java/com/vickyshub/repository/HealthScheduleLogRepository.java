package com.vickyshub.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.HealthScheduleLog;

public interface HealthScheduleLogRepository extends JpaRepository<HealthScheduleLog, Long> {
	List<HealthScheduleLog> findByUserIdOrderByLogDateAscIdAsc(Long userId);
	Optional<HealthScheduleLog> findByUserIdAndMedicineIdAndLogDateAndSlot(Long userId, Long medicineId, LocalDate logDate, String slot);
	void deleteByUserId(Long userId);
	void deleteByMedicineId(Long medicineId);
	long countByUserId(Long userId);
}
