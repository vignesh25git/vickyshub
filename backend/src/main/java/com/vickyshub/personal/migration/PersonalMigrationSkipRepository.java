package com.vickyshub.personal.migration;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonalMigrationSkipRepository extends JpaRepository<PersonalMigrationSkip, Long> {

	void deleteByRunId(Long runId);
}
