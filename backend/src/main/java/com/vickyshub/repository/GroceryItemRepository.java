package com.vickyshub.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.GroceryItem;

public interface GroceryItemRepository extends JpaRepository<GroceryItem, Long> {

	List<GroceryItem> findByUserIdOrderByNameAsc(Long userId);

	Optional<GroceryItem> findByUserIdAndNameIgnoreCase(Long userId, String name);
}
