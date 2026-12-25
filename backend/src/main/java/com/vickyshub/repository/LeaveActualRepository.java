package com.vickyshub.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.LeaveActual;

public interface LeaveActualRepository extends JpaRepository<LeaveActual, Long> {

	List<LeaveActual> findByUserIdOrderByLeaveDateAscIdAsc(Long userId);

	Optional<LeaveActual> findByIdAndUserId(Long id, Long userId);

	Optional<LeaveActual> findByUserIdAndLeaveDate(Long userId, LocalDate leaveDate);

	List<LeaveActual> findByUserIdAndFromPlanId(Long userId, Long fromPlanId);

	void deleteByUserIdAndFromPlanId(Long userId, Long fromPlanId);

	void deleteByUserId(Long userId);

	long countByUserId(Long userId);
}
