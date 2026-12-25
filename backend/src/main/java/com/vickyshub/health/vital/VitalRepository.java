package com.vickyshub.health.vital;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.health.vital.Vital;

public interface VitalRepository extends JpaRepository<Vital, Long> {
	List<Vital> findByUserIdOrderByReadingDateDescIdDesc(Long userId);
	java.util.Optional<Vital> findByUserIdAndCode(Long userId, String code);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
