package com.vickyshub.health.migration;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthMigrationRunRepository extends JpaRepository<HealthMigrationRun, Long> {

	Optional<HealthMigrationRun> findByUserId(Long userId);
}
