package com.vickyshub.tax.migration;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxMigrationRunRepository extends JpaRepository<TaxMigrationRun, Long> {

	Optional<TaxMigrationRun> findByUserId(Long userId);
}
