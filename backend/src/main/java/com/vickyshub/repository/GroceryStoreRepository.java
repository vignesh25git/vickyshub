package com.vickyshub.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.GroceryStore;

public interface GroceryStoreRepository extends JpaRepository<GroceryStore, Long> {

	Optional<GroceryStore> findByUserIdAndNameIgnoreCase(Long userId, String name);
}
