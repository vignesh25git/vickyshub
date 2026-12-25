package com.vickyshub.personal.purchase;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.purchase.Purchase;

public interface PersonalPurchaseRepository extends JpaRepository<Purchase, Long> {
	java.util.List<Purchase> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
	java.util.Optional<Purchase> findByUserIdAndCode(Long userId, String code);
}

