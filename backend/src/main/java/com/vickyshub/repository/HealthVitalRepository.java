package com.vickyshub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.HealthVital;

public interface HealthVitalRepository extends JpaRepository<HealthVital, Long> {
	List<HealthVital> findByUserIdOrderByReadingDateDescIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
