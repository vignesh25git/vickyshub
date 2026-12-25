package com.vickyshub.personal.utility;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.utility.UtilityFamily;

public interface UtilityFamilyRepository extends JpaRepository<UtilityFamily, Long> {
	java.util.List<UtilityFamily> findByUserIdOrderByIdAsc(Long userId);
	void deleteByUserId(Long userId);
	java.util.Optional<UtilityFamily> findByUserIdAndCode(Long userId, String code);
}

