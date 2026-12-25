package com.vickyshub.tax.common;

import java.util.List;

import org.springframework.stereotype.Service;

import com.vickyshub.tax.advance.TaxAdvanceDto;
import com.vickyshub.tax.advance.TaxAdvanceService;
import com.vickyshub.tax.backup.TaxBackupService;
import com.vickyshub.tax.dashboard.TaxDashboardDto;
import com.vickyshub.tax.dashboard.TaxDashboardService;
import com.vickyshub.tax.deduction.TaxDeductionDto;
import com.vickyshub.tax.deduction.TaxDeductionService;
import com.vickyshub.tax.deduction.TaxDeductionsViewDto;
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
import com.vickyshub.tax.setting.TaxSettingService;
import com.vickyshub.tax.setting.TaxSettingsDto;
import com.vickyshub.tax.year.TaxYearDto;
import com.vickyshub.tax.year.TaxYearService;

@Service
public class TaxService {

	private final TaxStore store;
	private final TaxDashboardService dashboard;
	private final TaxSettingService settings;
	private final TaxYearService years;
	private final TaxEarningService earnings;
	private final TaxDefinitionService definitions;
	private final TaxDeductionService deductions;
	private final TaxPropertyService properties;
	private final TaxHoldingService holdings;
	private final TaxSaleService sales;
	private final TaxDividendService dividends;
	private final TaxAdvanceService advances;
	private final TaxOtherIncomeService otherIncome;
	private final TaxRuleService rules;
	private final TaxBackupService backups;

	public TaxService(
			TaxStore store,
			TaxDashboardService dashboard,
			TaxSettingService settings,
			TaxYearService years,
			TaxEarningService earnings,
			TaxDefinitionService definitions,
			TaxDeductionService deductions,
			TaxPropertyService properties,
			TaxHoldingService holdings,
			TaxSaleService sales,
			TaxDividendService dividends,
			TaxAdvanceService advances,
			TaxOtherIncomeService otherIncome,
			TaxRuleService rules,
			TaxBackupService backups) {
		this.store = store;
		this.dashboard = dashboard;
		this.settings = settings;
		this.years = years;
		this.earnings = earnings;
		this.definitions = definitions;
		this.deductions = deductions;
		this.properties = properties;
		this.holdings = holdings;
		this.sales = sales;
		this.dividends = dividends;
		this.advances = advances;
		this.otherIncome = otherIncome;
		this.rules = rules;
		this.backups = backups;
	}

	public boolean hasRows(Long userId) {
		return store.years.countByUserId(userId) > 0 || store.holdings.countByUserId(userId) > 0;
	}

	public TaxDocumentDto document(String username) {
		return store.document(username);
	}

	public TaxComputeDto compute(String username, String fy) {
		return dashboard.compute(username, fy);
	}

	public TaxDashboardDto dashboard(String username) {
		return dashboard.dashboard(username);
	}

	public TaxYearDto year(String username, String fy) {
		return years.year(username, fy);
	}

	public List<TaxMonthDto> earnings(String username, String fy) {
		return earnings.earnings(username, fy);
	}

	public TaxDeductionsViewDto deductions(String username, String fy) {
		return deductions.deductions(username, fy);
	}

	public List<TaxPropertyDto> properties(String username, String fy) {
		return properties.properties(username, fy);
	}

	public List<TaxAdvanceDto> advance(String username, String fy) {
		return advances.advance(username, fy);
	}

	public List<TaxHoldingDto> holdings(String username) {
		return holdings.holdings(username);
	}

	public List<TaxSaleDto> sales(String username, String fy) {
		return sales.sales(username, fy);
	}

	public List<TaxOtherIncomeDto> otherIncome(String username, String fy) {
		return otherIncome.otherIncome(username, fy);
	}

	public TaxSettingsDto settings(String username) {
		return settings.settings(username);
	}

	public TaxSettingsDto saveSettings(String username, TaxSettingsDto dto) {
		return settings.saveSettings(username, dto);
	}

	public TaxYearDto saveYear(String username, String fy, TaxYearDto dto) {
		return years.saveYear(username, fy, dto);
	}

	public TaxMonthDto saveMonth(String username, String fy, int index, TaxMonthDto dto) {
		return earnings.saveMonth(username, fy, index, dto);
	}

	public TaxDefinitionDto saveDefinition(String username, String fy, String component, TaxDefinitionDto dto) {
		return definitions.saveDefinition(username, fy, component, dto);
	}

	public TaxDeductionDto saveDeduction(String username, String fy, String section, String key, TaxDeductionDto dto) {
		return deductions.saveDeduction(username, fy, section, key, dto);
	}

	public TaxPropertyDto createProperty(String username, String fy, TaxPropertyDto dto) {
		return properties.createProperty(username, fy, dto);
	}

	public TaxPropertyDto updateProperty(String username, Long id, TaxPropertyDto dto) {
		return properties.updateProperty(username, id, dto);
	}

	public void deleteProperty(String username, Long id) {
		properties.deleteProperty(username, id);
	}

	public TaxHoldingDto createHolding(String username, TaxHoldingDto dto) {
		return holdings.createHolding(username, dto);
	}

	public TaxHoldingDto updateHolding(String username, String code, TaxHoldingDto dto) {
		return holdings.updateHolding(username, code, dto);
	}

	public void deleteHolding(String username, String code) {
		holdings.deleteHolding(username, code);
	}

	public TaxSaleDto createSale(String username, String fy, TaxSaleDto dto) {
		return sales.createSale(username, fy, dto);
	}

	public TaxSaleDto updateSale(String username, Long id, TaxSaleDto dto) {
		return sales.updateSale(username, id, dto);
	}

	public void deleteSale(String username, Long id) {
		sales.deleteSale(username, id);
	}

	public TaxDividendDto createDividend(String username, String fy, TaxDividendDto dto) {
		return dividends.createDividend(username, fy, dto);
	}

	public TaxDividendDto updateDividend(String username, Long id, TaxDividendDto dto) {
		return dividends.updateDividend(username, id, dto);
	}

	public void deleteDividend(String username, Long id) {
		dividends.deleteDividend(username, id);
	}

	public TaxAdvanceDto createAdvance(String username, String fy, TaxAdvanceDto dto) {
		return advances.createAdvance(username, fy, dto);
	}

	public TaxAdvanceDto updateAdvance(String username, Long id, TaxAdvanceDto dto) {
		return advances.updateAdvance(username, id, dto);
	}

	public void deleteAdvance(String username, Long id) {
		advances.deleteAdvance(username, id);
	}

	public TaxOtherIncomeDto createOther(String username, String fy, TaxOtherIncomeDto dto) {
		return otherIncome.createOther(username, fy, dto);
	}

	public TaxOtherIncomeDto updateOther(String username, Long id, TaxOtherIncomeDto dto) {
		return otherIncome.updateOther(username, id, dto);
	}

	public void deleteOther(String username, Long id) {
		otherIncome.deleteOther(username, id);
	}

	public TaxFyRuleDto saveRule(String username, String fy, TaxFyRuleDto dto) {
		return rules.saveRule(username, fy, dto);
	}

	public TaxDocumentDto replaceFromBackup(String username, TaxDocumentDto root) {
		return backups.replaceFromBackup(username, root);
	}

	public void migrate(String username, TaxDocumentDto root) {
		backups.migrate(username, root);
	}
}
