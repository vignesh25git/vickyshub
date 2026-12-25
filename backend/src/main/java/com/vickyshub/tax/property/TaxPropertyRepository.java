package com.vickyshub.tax.property;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.tax.property.TaxProperty;

public interface TaxPropertyRepository extends JpaRepository<TaxProperty, Long> {
	java.util.List<TaxProperty> findByYearIdOrderByIdAsc(Long yearId);
	void deleteByUserId(Long userId);

	java.util.Optional<TaxProperty> findByUserIdAndId(Long userId, Long id);
	java.util.List<TaxProperty> findByUserId(Long userId);
	long countByUserId(Long userId);
	void deleteByYearId(Long yearId);
}
