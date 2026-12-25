package com.vickyshub.grocery.migration;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MigrationSkipRepository extends JpaRepository<MigrationSkip, Long> {

	List<MigrationSkip> findByRunId(Long runId);

	void deleteByRunId(Long runId);
}
