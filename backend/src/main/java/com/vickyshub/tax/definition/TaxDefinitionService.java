package com.vickyshub.tax.definition;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.tax.common.TaxStore;
import com.vickyshub.tax.earning.TaxEarningService;
import com.vickyshub.tax.earning.TaxMonthDto;
import com.vickyshub.tax.year.TaxYear;
import com.vickyshub.tax.year.TaxYearDto;
import com.vickyshub.tax.year.TaxYearService;

@Service
public class TaxDefinitionService {

	private final TaxStore store;
	private final TaxYearService years;
	private final TaxEarningService earnings;

	public TaxDefinitionService(TaxStore store, TaxYearService years, TaxEarningService earnings) {
		this.store = store;
		this.years = years;
		this.earnings = earnings;
	}

	@Transactional
	public TaxDefinitionDto saveDefinition(String username, String fy, String component, TaxDefinitionDto dto) {
		TaxYear year = store.requireYear(username, fy);
		TaxDefinition row = store.definitions.findByYearIdAndComponent(year.getId(), component).orElseGet(TaxDefinition::new);
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		row.setComponent(component);
		row.setMonthly(store.mapper.money(dto == null ? null : dto.monthly()));
		row.setAnnual(store.mapper.money(dto == null ? null : dto.annual()));
		row.setComment(dto == null ? null : dto.comment());
		store.definitions.save(row);
		return new TaxDefinitionDto(row.getMonthly(), row.getAnnual(), store.mapper.nvl(row.getComment()));
	}

	@Transactional
	public TaxYearDto applyToOpenMonths(String username, String fy) {
		TaxYearDto year = years.year(username, fy);
		Map<String, TaxDefinitionDto> def = year.def() == null ? Map.of() : year.def();
		int index = 0;
		for (TaxMonthDto month : year.months()) {
			if (month.it() == null || month.it().compareTo(BigDecimal.ZERO) <= 0) {
				earnings.saveMonth(username, fy, index, applyDef(month, def));
			}
			index++;
		}
		return years.year(username, fy);
	}

	private TaxMonthDto applyDef(TaxMonthDto month, Map<String, TaxDefinitionDto> def) {
		return new TaxMonthDto(
				monthly(def, "basic", month.basic()),
				monthly(def, "hra", month.hra()),
				monthly(def, "special", month.special()),
				monthly(def, "conveyance", month.conveyance()),
				monthly(def, "medical", month.medical()),
				monthly(def, "payout", month.payout()),
				monthly(def, "arrears", month.arrears()),
				monthly(def, "food", month.food()),
				monthly(def, "pf", month.pf()),
				monthly(def, "vpf", month.vpf()),
				month.pt(), month.it(), month.hraEx(), month.foodEx());
	}

	private BigDecimal monthly(Map<String, TaxDefinitionDto> def, String key, BigDecimal fallback) {
		TaxDefinitionDto row = def.get(key);
		return row == null || row.monthly() == null ? fallback : row.monthly();
	}
}
