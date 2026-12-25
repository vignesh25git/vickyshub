package com.vickyshub.tax.definition;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.tax.definition.TaxDefinition;

public interface TaxDefinitionRepository extends JpaRepository<TaxDefinition, Long> {
	java.util.List<TaxDefinition> findByYearIdOrderByIdAsc(Long yearId);
	void deleteByUserId(Long userId);
	void deleteByYearId(Long yearId);

	java.util.Optional<TaxDefinition> findByYearIdAndComponent(Long yearId, String component);
	long countByUserId(Long userId);
}
