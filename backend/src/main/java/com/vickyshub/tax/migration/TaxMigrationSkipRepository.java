package com.vickyshub.tax.migration;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxMigrationSkipRepository extends JpaRepository<TaxMigrationSkip, Long> {

	void deleteByRunId(Long runId);
}
