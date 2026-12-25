package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.TaxDefinition;

public interface TaxDefinitionRepository extends JpaRepository<TaxDefinition, Long> {
	java.util.List<TaxDefinition> findByYearIdOrderByIdAsc(Long yearId);
	void deleteByUserId(Long userId);
}
