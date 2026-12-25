package com.vickyshub.tax.rule;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.tax.common.TaxStore;

@Service
public class TaxRuleService {

	private final TaxStore store;

	public TaxRuleService(TaxStore store) {
		this.store = store;
	}

	@Transactional
	public TaxFyRuleDto saveRule(String username, String fy, TaxFyRuleDto dto) {
		Long userId = store.userId(username);
		TaxFyRule rule = store.rules.findByUserIdAndFyKey(userId, fy).orElseGet(TaxFyRule::new);
		rule.setUserId(userId);
		rule.setFyKey(fy);
		applyRule(rule, dto);
		return store.mapper.rule(store.rules.save(rule));
	}

	@Transactional
	public void deleteRule(String username, String fy) {
		store.rules.deleteByUserIdAndFyKey(store.userId(username), fy);
	}

	void applyRule(TaxFyRule rule, TaxFyRuleDto dto) {
		if (dto == null) {
			return;
		}
		rule.setLabel(dto.label());
		rule.setStartYear(dto.start());
		rule.setStdNew(dto.stdNew());
		rule.setStdOld(dto.stdOld());
		rule.setRebateNewLimit(dto.rebateNew() == null || dto.rebateNew().limit() == null ? null : BigDecimal.valueOf(dto.rebateNew().limit()));
		rule.setRebateNewMax(dto.rebateNew() == null || dto.rebateNew().max() == null ? null : BigDecimal.valueOf(dto.rebateNew().max()));
		rule.setRebateOldLimit(dto.rebateOld() == null || dto.rebateOld().limit() == null ? null : BigDecimal.valueOf(dto.rebateOld().limit()));
		rule.setRebateOldMax(dto.rebateOld() == null || dto.rebateOld().max() == null ? null : BigDecimal.valueOf(dto.rebateOld().max()));
		rule.setFoodCap(dto.foodCap());
		rule.setFoodNew(dto.foodNew());
		rule.setStcgEq(dto.stcgEq());
		rule.setLtcgEq(dto.ltcgEq());
		rule.setLtcgEx(dto.ltcgEx());
		rule.setLtcgOt(dto.ltcgOt());
		rule.setNewSlabs(store.mapper.json(dto.newSlabs()));
		rule.setOldSlabs(store.mapper.json(dto.oldSlabs()));
	}
}
