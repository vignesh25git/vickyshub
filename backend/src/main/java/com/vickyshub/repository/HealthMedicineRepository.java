package com.vickyshub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.HealthMedicine;

public interface HealthMedicineRepository extends JpaRepository<HealthMedicine, Long> {
	List<HealthMedicine> findByUserIdOrderByNameAscIdAsc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
