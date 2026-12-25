package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.HealthState;

public interface HealthStateRepository extends JpaRepository<HealthState, Long> {
}
