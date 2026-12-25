package com.vickyshub.tax.common;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.vickyshub.exception.ApiException;
import com.vickyshub.service.UserService;
import com.vickyshub.tax.advance.TaxAdvancePaymentRepository;
import com.vickyshub.tax.deduction.TaxDeductionRepository;
import com.vickyshub.tax.definition.TaxDefinitionRepository;
import com.vickyshub.tax.dividend.TaxDividendRepository;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.earning.TaxMonthEarningRepository;
import com.vickyshub.tax.holding.TaxHoldingRepository;
import com.vickyshub.tax.income.TaxOtherIncomeRepository;
import com.vickyshub.tax.property.TaxPropertyRepository;
import com.vickyshub.tax.rule.TaxFyRule;
import com.vickyshub.tax.rule.TaxFyRuleDto;
import com.vickyshub.tax.rule.TaxFyRuleRepository;
import com.vickyshub.tax.sale.TaxSaleRepository;
import com.vickyshub.tax.setting.TaxSetting;
import com.vickyshub.tax.setting.TaxSettingRepository;
import com.vickyshub.tax.year.TaxYear;
import com.vickyshub.tax.year.TaxYearDto;
import com.vickyshub.tax.year.TaxYearRepository;

import jakarta.persistence.EntityManager;

@Component
public class TaxStore {

	public final UserService users;
	public final EntityManager entityManager;
	public final TaxMapper mapper;
	public final TaxSettingRepository settings;
	public final TaxFyRuleRepository rules;
	public final TaxYearRepository years;
	public final TaxMonthEarningRepository months;
	public final TaxDefinitionRepository definitions;
	public final TaxDeductionRepository deductions;
	public final TaxPropertyRepository properties;
	public final TaxHoldingRepository holdings;
	public final TaxSaleRepository sales;
	public final TaxDividendRepository dividends;
	public final TaxAdvancePaymentRepository advances;
	public final TaxOtherIncomeRepository otherIncome;

	public TaxStore(
			UserService users,
			EntityManager entityManager,
			TaxMapper mapper,
			TaxSettingRepository settings,
			TaxFyRuleRepository rules,
			TaxYearRepository years,
			TaxMonthEarningRepository months,
			TaxDefinitionRepository definitions,
			TaxDeductionRepository deductions,
			TaxPropertyRepository properties,
			TaxHoldingRepository holdings,
			TaxSaleRepository sales,
			TaxDividendRepository dividends,
			TaxAdvancePaymentRepository advances,
			TaxOtherIncomeRepository otherIncome) {
		this.users = users;
		this.entityManager = entityManager;
		this.mapper = mapper;
		this.settings = settings;
		this.rules = rules;
		this.years = years;
		this.months = months;
		this.definitions = definitions;
		this.deductions = deductions;
		this.properties = properties;
		this.holdings = holdings;
		this.sales = sales;
		this.dividends = dividends;
		this.advances = advances;
		this.otherIncome = otherIncome;
	}

	public Long userId(String username) {
		return users.requireByUsername(username).getId();
	}

	public TaxYear requireYear(String username, String fy) {
		return years.findByUserIdAndFyKey(userId(username), fy)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tax year not found"));
	}

	public TaxDocumentDto document(String username) {
		return documentFor(userId(username));
	}

	public TaxDocumentDto documentFor(Long userId) {
		TaxSetting setting = settings.findById(userId).orElse(null);
		Map<String, TaxYearDto> yearMap = new LinkedHashMap<>();
		for (TaxYear year : years.findByUserIdOrderByFyKeyAsc(userId)) {
			yearMap.put(year.getFyKey(), mapper.year(
					year,
					months.findByYearIdOrderByMonthIndexAsc(year.getId()),
					definitions.findByYearIdOrderByIdAsc(year.getId()),
					deductions.findByYearIdOrderByIdAsc(year.getId()),
					properties.findByYearIdOrderByIdAsc(year.getId()),
					sales.findByYearIdOrderByIdAsc(year.getId()),
					dividends.findByYearIdOrderByIdAsc(year.getId()),
					advances.findByYearIdOrderBySortOrderAsc(year.getId()),
					otherIncome.findByYearIdOrderBySortOrderAsc(year.getId())));
		}
		Map<String, TaxFyRuleDto> extra = new LinkedHashMap<>();
		for (TaxFyRule rule : rules.findByUserIdOrderByIdAsc(userId)) {
			extra.put(rule.getFyKey(), mapper.rule(rule));
		}
		return new TaxDocumentDto(
				setting == null ? "2026-27" : setting.getCurrentFy(),
				yearMap,
				extra,
				holdings.findByUserIdOrderByBuyDateAscIdAsc(userId).stream().map(mapper::holding).toList());
	}

	public void clear(Long userId) {
		months.deleteByUserId(userId);
		definitions.deleteByUserId(userId);
		deductions.deleteByUserId(userId);
		properties.deleteByUserId(userId);
		sales.deleteByUserId(userId);
		dividends.deleteByUserId(userId);
		advances.deleteByUserId(userId);
		otherIncome.deleteByUserId(userId);
		years.deleteByUserId(userId);
		rules.deleteByUserId(userId);
		holdings.deleteByUserId(userId);
		settings.deleteByUserId(userId);
		entityManager.flush();
	}

	public String or(String value, String fallback) {
		return value == null || value.isBlank() ? fallback : value;
	}
}
