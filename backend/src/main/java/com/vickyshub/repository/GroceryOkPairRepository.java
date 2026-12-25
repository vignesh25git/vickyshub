package com.vickyshub.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.GroceryOkPair;

public interface GroceryOkPairRepository extends JpaRepository<GroceryOkPair, Long> {

	List<GroceryOkPair> findByUserId(Long userId);

	void deleteByUserId(Long userId);

	boolean existsByUserIdAndLeftNameAndRightName(Long userId, String leftName, String rightName);
}
