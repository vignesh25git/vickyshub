package com.vickyshub.health;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthStateRepository extends JpaRepository<HealthState, Long> {
}
