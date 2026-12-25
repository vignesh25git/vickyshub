package com.vickyshub.leave.migration;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveMigrationRunRepository extends JpaRepository<LeaveMigrationRun, Long> {

	Optional<LeaveMigrationRun> findByUserId(Long userId);
}
