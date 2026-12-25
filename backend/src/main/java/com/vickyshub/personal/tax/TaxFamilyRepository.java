package com.vickyshub.personal.tax;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.tax.TaxFamily;

public interface TaxFamilyRepository extends JpaRepository<TaxFamily, Long> {
	java.util.List<TaxFamily> findByUserIdOrderByIdAsc(Long userId);
	void deleteByUserId(Long userId);
	java.util.Optional<TaxFamily> findByUserIdAndCode(Long userId, String code);
}

