package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.GroceryState;

public interface GroceryStateRepository extends JpaRepository<GroceryState, Long> {
}
