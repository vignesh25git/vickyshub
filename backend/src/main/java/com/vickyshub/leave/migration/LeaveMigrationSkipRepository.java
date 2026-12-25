package com.vickyshub.leave.migration;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveMigrationSkipRepository extends JpaRepository<LeaveMigrationSkip, Long> {

	void deleteByRunId(Long runId);
}
