package com.vickyshub.personal.utility;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.utility.UtilityBill;

public interface UtilityBillRepository extends JpaRepository<UtilityBill, Long> {
	java.util.List<UtilityBill> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
	java.util.Optional<UtilityBill> findByUserIdAndCode(Long userId, String code);
}

