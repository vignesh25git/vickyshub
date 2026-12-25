package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.TaxFyRule;

public interface TaxFyRuleRepository extends JpaRepository<TaxFyRule, Long> {
	java.util.List<TaxFyRule> findByUserIdOrderByIdAsc(Long userId);
	void deleteByUserId(Long userId);
}
