package com.vickyshub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.HealthVisit;

public interface HealthVisitRepository extends JpaRepository<HealthVisit, Long> {
	List<HealthVisit> findByUserIdOrderByVisitDateDescIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
