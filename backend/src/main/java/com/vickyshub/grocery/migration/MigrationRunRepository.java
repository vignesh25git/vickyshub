package com.vickyshub.grocery.migration;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MigrationRunRepository extends JpaRepository<MigrationRun, Long> {

	Optional<MigrationRun> findByUserId(Long userId);
}
