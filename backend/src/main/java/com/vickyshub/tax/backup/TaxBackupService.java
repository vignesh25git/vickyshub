package com.vickyshub.tax.backup;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.tax.advance.TaxAdvanceDto;
import com.vickyshub.tax.advance.TaxAdvanceService;
import com.vickyshub.tax.common.TaxStore;
import com.vickyshub.tax.deduction.TaxDeductionDto;
import com.vickyshub.tax.deduction.TaxDeductionService;
import com.vickyshub.tax.definition.TaxDefinitionDto;
import com.vickyshub.tax.definition.TaxDefinitionService;
import com.vickyshub.tax.dividend.TaxDividendDto;
import com.vickyshub.tax.dividend.TaxDividendService;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.earning.TaxEarningService;
import com.vickyshub.tax.earning.TaxMonthDto;
import com.vickyshub.tax.holding.TaxHoldingDto;
import com.vickyshub.tax.holding.TaxHoldingService;
import com.vickyshub.tax.income.TaxOtherIncomeDto;
import com.vickyshub.tax.income.TaxOtherIncomeService;
import com.vickyshub.tax.property.TaxPropertyDto;
import com.vickyshub.tax.property.TaxPropertyService;
import com.vickyshub.tax.rule.TaxFyRuleDto;
import com.vickyshub.tax.rule.TaxRuleService;
import com.vickyshub.tax.sale.TaxSaleDto;
import com.vickyshub.tax.sale.TaxSaleService;
import com.vickyshub.tax.setting.TaxSetting;
import com.vickyshub.tax.year.TaxYearDto;
import com.vickyshub.tax.year.TaxYearService;

@Service
public class TaxBackupService {

	private final TaxStore store;
	private final TaxYearService years;
	private final TaxEarningService earnings;
	private final TaxDefinitionService definitions;
	private final TaxDeductionService deductions;
	private final TaxPropertyService properties;
	private final TaxSaleService sales;
	private final TaxDividendService dividends;
	private final TaxAdvanceService advances;
	private final TaxOtherIncomeService otherIncome;
	private final TaxRuleService rules;
	private final TaxHoldingService holdings;

	public TaxBackupService(
			TaxStore store,
			TaxYearService years,
			TaxEarningService earnings,
			TaxDefinitionService definitions,
			TaxDeductionService deductions,
			TaxPropertyService properties,
			TaxSaleService sales,
			TaxDividendService dividends,
			TaxAdvanceService advances,
			TaxOtherIncomeService otherIncome,
			TaxRuleService rules,
			TaxHoldingService holdings) {
		this.store = store;
		this.years = years;
		this.earnings = earnings;
		this.definitions = definitions;
		this.deductions = deductions;
		this.properties = properties;
		this.sales = sales;
		this.dividends = dividends;
		this.advances = advances;
		this.otherIncome = otherIncome;
		this.rules = rules;
		this.holdings = holdings;
	}

	@Transactional
	public TaxDocumentDto replaceFromBackup(String username, TaxDocumentDto root) {
		migrate(username, root);
		return store.document(username);
	}

	@Transactional
	public void migrate(String username, TaxDocumentDto root) {
		Long userId = store.userId(username);
		store.clear(userId);
		if (root == null) {
			return;
		}
		TaxSetting setting = new TaxSetting();
		setting.setUserId(userId);
		setting.setCurrentFy(store.or(root.fy(), "2026-27"));
		store.settings.save(setting);
		if (root.extraYears() != null) {
			root.extraYears().forEach((fy, rule) -> rules.saveRule(username, fy, rule));
		}
		if (root.years() != null) {
			root.years().forEach((fy, year) -> saveYearTree(username, fy, year));
		}
		if (root.holdings() != null) {
			for (TaxHoldingDto holding : root.holdings()) {
				holdings.createHolding(username, holding);
			}
		}
	}

	private void saveYearTree(String username, String fy, TaxYearDto dto) {
		years.saveYear(username, fy, dto);
		if (dto.months() != null) {
			int index = 0;
			for (TaxMonthDto month : dto.months()) {
				earnings.saveMonth(username, fy, index++, month);
			}
		}
		if (dto.def() != null) {
			dto.def().forEach((component, item) -> definitions.saveDefinition(username, fy, component, item));
		}
		saveDeductionSection(username, fy, "c80", dto.c80());
		saveDeductionSection(username, fy, "via", dto.via());
		saveDeductionSection(username, fy, "ccd", dto.ccd());
		if (dto.props() != null) {
			for (TaxPropertyDto prop : dto.props()) {
				properties.createProperty(username, fy, prop);
			}
		}
		if (dto.sales() != null) {
			for (TaxSaleDto sale : dto.sales()) {
				sales.createSale(username, fy, sale);
			}
		}
		if (dto.dividends() != null) {
			for (TaxDividendDto dividend : dto.dividends()) {
				dividends.createDividend(username, fy, dividend);
			}
		}
		if (dto.advance() != null) {
			for (TaxAdvanceDto advance : dto.advance()) {
				advances.createAdvance(username, fy, advance);
			}
		}
		if (dto.otherIncome() != null) {
			for (TaxOtherIncomeDto other : dto.otherIncome()) {
				otherIncome.createOther(username, fy, other);
			}
		}
	}

	private void saveDeductionSection(String username, String fy, String section, java.util.Map<String, TaxDeductionDto> rows) {
		if (rows == null) {
			return;
		}
		rows.forEach((key, item) -> deductions.saveDeduction(username, fy, section, key, item));
	}
}
