package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.TaxProperty;

public interface TaxPropertyRepository extends JpaRepository<TaxProperty, Long> {
	java.util.List<TaxProperty> findByYearIdOrderByIdAsc(Long yearId);
	void deleteByUserId(Long userId);
}
