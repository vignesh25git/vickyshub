package com.vickyshub.health.visit;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.health.visit.Visit;

public interface VisitRepository extends JpaRepository<Visit, Long> {
	List<Visit> findByUserIdOrderByVisitDateDescIdDesc(Long userId);
	java.util.Optional<Visit> findByUserIdAndCode(Long userId, String code);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
