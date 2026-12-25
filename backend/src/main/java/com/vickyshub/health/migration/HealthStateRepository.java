package com.vickyshub.health.migration;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.health.migration.HealthState;

public interface HealthStateRepository extends JpaRepository<HealthState, Long> {
}
