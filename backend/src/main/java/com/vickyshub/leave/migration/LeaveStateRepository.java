package com.vickyshub.leave.migration;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveStateRepository extends JpaRepository<LeaveState, Long> {
}
