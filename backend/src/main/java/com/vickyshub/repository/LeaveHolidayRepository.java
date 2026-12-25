package com.vickyshub.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.LeaveHoliday;

public interface LeaveHolidayRepository extends JpaRepository<LeaveHoliday, Long> {

	List<LeaveHoliday> findByUserIdOrderByHolidayDateAsc(Long userId);

	Optional<LeaveHoliday> findByIdAndUserId(Long id, Long userId);

	Optional<LeaveHoliday> findByUserIdAndHolidayDate(Long userId, LocalDate holidayDate);

	void deleteByUserId(Long userId);

	long countByUserId(Long userId);
}
