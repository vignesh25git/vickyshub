package com.vickyshub.leave.actual;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActualLeaveRepository extends JpaRepository<ActualLeave, Long> {

	List<ActualLeave> findByUserIdOrderByLeaveDateAscIdAsc(Long userId);

	Optional<ActualLeave> findByIdAndUserId(Long id, Long userId);

	Optional<ActualLeave> findByUserIdAndLeaveDate(Long userId, LocalDate leaveDate);

	List<ActualLeave> findByUserIdAndFromPlanId(Long userId, Long fromPlanId);

	void deleteByUserIdAndFromPlanId(Long userId, Long fromPlanId);

	void deleteByUserId(Long userId);

	long countByUserId(Long userId);
}
