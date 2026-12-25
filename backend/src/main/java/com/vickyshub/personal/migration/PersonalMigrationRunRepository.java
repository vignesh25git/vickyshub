package com.vickyshub.personal.migration;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonalMigrationRunRepository extends JpaRepository<PersonalMigrationRun, Long> {

	Optional<PersonalMigrationRun> findByUserId(Long userId);
}
