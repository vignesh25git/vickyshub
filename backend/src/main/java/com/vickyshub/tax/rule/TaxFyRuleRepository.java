package com.vickyshub.tax.rule;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.tax.rule.TaxFyRule;

public interface TaxFyRuleRepository extends JpaRepository<TaxFyRule, Long> {
	java.util.List<TaxFyRule> findByUserIdOrderByIdAsc(Long userId);
	void deleteByUserId(Long userId);

	java.util.Optional<TaxFyRule> findByUserIdAndFyKey(Long userId, String fyKey);
	void deleteByUserIdAndFyKey(Long userId, String fyKey);
	long countByUserId(Long userId);
}
