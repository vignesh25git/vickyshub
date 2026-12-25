package com.vickyshub.leave.planned;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlannedLeaveRepository extends JpaRepository<PlannedLeave, Long> {

	List<PlannedLeave> findByUserIdOrderByStartDateAscIdAsc(Long userId);

	Optional<PlannedLeave> findByIdAndUserId(Long id, Long userId);

	void deleteByUserId(Long userId);

	long countByUserId(Long userId);
}
