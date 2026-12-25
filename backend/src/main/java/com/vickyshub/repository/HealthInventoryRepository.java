package com.vickyshub.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.HealthInventory;

public interface HealthInventoryRepository extends JpaRepository<HealthInventory, Long> {
	List<HealthInventory> findByUserIdOrderByMedicineNameAscIdAsc(Long userId);
	Optional<HealthInventory> findByIdAndUserId(Long id, Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
