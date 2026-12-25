package com.vickyshub.health.inventory;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.health.inventory.InventoryItem;

public interface InventoryRepository extends JpaRepository<InventoryItem, Long> {
	List<InventoryItem> findByUserIdOrderByMedicineNameAscIdAsc(Long userId);
	Optional<InventoryItem> findByIdAndUserId(Long id, Long userId);
	Optional<InventoryItem> findByUserIdAndCode(Long userId, String code);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
