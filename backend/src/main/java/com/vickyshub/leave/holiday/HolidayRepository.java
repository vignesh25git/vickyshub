package com.vickyshub.leave.holiday;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HolidayRepository extends JpaRepository<Holiday, Long> {

	List<Holiday> findByUserIdOrderByHolidayDateAsc(Long userId);

	Optional<Holiday> findByIdAndUserId(Long id, Long userId);

	Optional<Holiday> findByUserIdAndHolidayDate(Long userId, LocalDate holidayDate);

	void deleteByUserId(Long userId);

	long countByUserId(Long userId);
}
