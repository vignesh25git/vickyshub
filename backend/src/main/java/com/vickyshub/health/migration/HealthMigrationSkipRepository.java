package com.vickyshub.health.migration;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthMigrationSkipRepository extends JpaRepository<HealthMigrationSkip, Long> {

	void deleteByRunId(Long runId);
}
