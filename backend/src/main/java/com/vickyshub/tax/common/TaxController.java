package com.vickyshub.tax.common;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.tax.advance.TaxAdvanceDto;
import com.vickyshub.tax.dashboard.TaxDashboardDto;
import com.vickyshub.tax.deduction.TaxDeductionDto;
import com.vickyshub.tax.deduction.TaxDeductionsViewDto;
import com.vickyshub.tax.definition.TaxDefinitionDto;
import com.vickyshub.tax.dividend.TaxDividendDto;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.earning.TaxMonthDto;
import com.vickyshub.tax.holding.TaxHoldingDto;
import com.vickyshub.tax.income.TaxOtherIncomeDto;
import com.vickyshub.tax.property.TaxPropertyDto;
import com.vickyshub.tax.rule.TaxFyRuleDto;
import com.vickyshub.tax.sale.TaxSaleDto;
import com.vickyshub.tax.setting.TaxSettingsDto;
import com.vickyshub.tax.year.TaxYearDto;

@RestController
@RequestMapping("/api/tax")
public class TaxController {

	private final TaxService tax;

	public TaxController(TaxService tax) {
		this.tax = tax;
	}

	@GetMapping
	public TaxDocumentDto document(Authentication authentication) {
		return tax.document(authentication.getName());
	}

	@GetMapping("/dashboard")
	public TaxDashboardDto dashboard(Authentication authentication) {
		return tax.dashboard(authentication.getName());
	}

	@GetMapping("/compute")
	public TaxComputeDto compute(Authentication authentication, @RequestParam(required = false) String fy) {
		return tax.compute(authentication.getName(), fy);
	}

	@GetMapping("/year")
	public TaxYearDto year(Authentication authentication, @RequestParam String fy) {
		return tax.year(authentication.getName(), fy);
	}

	@GetMapping("/earnings")
	public List<TaxMonthDto> earnings(Authentication authentication, @RequestParam String fy) {
		return tax.earnings(authentication.getName(), fy);
	}

	@GetMapping("/deductions")
	public TaxDeductionsViewDto deductions(Authentication authentication, @RequestParam String fy) {
		return tax.deductions(authentication.getName(), fy);
	}

	@GetMapping("/properties")
	public List<TaxPropertyDto> properties(Authentication authentication, @RequestParam String fy) {
		return tax.properties(authentication.getName(), fy);
	}

	@GetMapping("/advance")
	public List<TaxAdvanceDto> advance(Authentication authentication, @RequestParam String fy) {
		return tax.advance(authentication.getName(), fy);
	}

	@GetMapping("/holdings")
	public List<TaxHoldingDto> holdings(Authentication authentication) {
		return tax.holdings(authentication.getName());
	}

	@GetMapping("/sales")
	public List<TaxSaleDto> sales(Authentication authentication, @RequestParam String fy) {
		return tax.sales(authentication.getName(), fy);
	}

	@GetMapping("/other-income")
	public List<TaxOtherIncomeDto> otherIncome(Authentication authentication, @RequestParam String fy) {
		return tax.otherIncome(authentication.getName(), fy);
	}

	@GetMapping("/settings")
	public TaxSettingsDto settings(Authentication authentication) {
		return tax.settings(authentication.getName());
	}

	@PutMapping("/settings")
	public TaxSettingsDto saveSettings(Authentication authentication, @RequestBody TaxSettingsDto body) {
		return tax.saveSettings(authentication.getName(), body);
	}

	@PutMapping("/years/{fy}")
	public TaxYearDto saveYear(Authentication authentication, @PathVariable String fy, @RequestBody TaxYearDto body) {
		return tax.saveYear(authentication.getName(), fy, body);
	}

	@PutMapping("/years/{fy}/months/{index}")
	public TaxMonthDto saveMonth(
			Authentication authentication,
			@PathVariable String fy,
			@PathVariable int index,
			@RequestBody TaxMonthDto body) {
		return tax.saveMonth(authentication.getName(), fy, index, body);
	}

	@PutMapping("/years/{fy}/definitions/{component}")
	public TaxDefinitionDto saveDefinition(
			Authentication authentication,
			@PathVariable String fy,
			@PathVariable String component,
			@RequestBody TaxDefinitionDto body) {
		return tax.saveDefinition(authentication.getName(), fy, component, body);
	}

	@PutMapping("/years/{fy}/deductions/{section}/{key}")
	public TaxDeductionDto saveDeduction(
			Authentication authentication,
			@PathVariable String fy,
			@PathVariable String section,
			@PathVariable String key,
			@RequestBody TaxDeductionDto body) {
		return tax.saveDeduction(authentication.getName(), fy, section, key, body);
	}

	@PostMapping("/years/{fy}/properties")
	@ResponseStatus(HttpStatus.CREATED)
	public TaxPropertyDto createProperty(Authentication authentication, @PathVariable String fy, @RequestBody TaxPropertyDto body) {
		return tax.createProperty(authentication.getName(), fy, body);
	}

	@PutMapping("/properties/{id}")
	public TaxPropertyDto updateProperty(Authentication authentication, @PathVariable Long id, @RequestBody TaxPropertyDto body) {
		return tax.updateProperty(authentication.getName(), id, body);
	}

	@DeleteMapping("/properties/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteProperty(Authentication authentication, @PathVariable Long id) {
		tax.deleteProperty(authentication.getName(), id);
	}

	@PostMapping("/holdings")
	@ResponseStatus(HttpStatus.CREATED)
	public TaxHoldingDto createHolding(Authentication authentication, @RequestBody TaxHoldingDto body) {
		return tax.createHolding(authentication.getName(), body);
	}

	@PutMapping("/holdings/{code}")
	public TaxHoldingDto updateHolding(Authentication authentication, @PathVariable String code, @RequestBody TaxHoldingDto body) {
		return tax.updateHolding(authentication.getName(), code, body);
	}

	@DeleteMapping("/holdings/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteHolding(Authentication authentication, @PathVariable String code) {
		tax.deleteHolding(authentication.getName(), code);
	}

	@PostMapping("/years/{fy}/sales")
	@ResponseStatus(HttpStatus.CREATED)
	public TaxSaleDto createSale(Authentication authentication, @PathVariable String fy, @RequestBody TaxSaleDto body) {
		return tax.createSale(authentication.getName(), fy, body);
	}

	@PutMapping("/sales/{id}")
	public TaxSaleDto updateSale(Authentication authentication, @PathVariable Long id, @RequestBody TaxSaleDto body) {
		return tax.updateSale(authentication.getName(), id, body);
	}

	@DeleteMapping("/sales/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteSale(Authentication authentication, @PathVariable Long id) {
		tax.deleteSale(authentication.getName(), id);
	}

	@PostMapping("/years/{fy}/dividends")
	@ResponseStatus(HttpStatus.CREATED)
	public TaxDividendDto createDividend(Authentication authentication, @PathVariable String fy, @RequestBody TaxDividendDto body) {
		return tax.createDividend(authentication.getName(), fy, body);
	}

	@PutMapping("/dividends/{id}")
	public TaxDividendDto updateDividend(Authentication authentication, @PathVariable Long id, @RequestBody TaxDividendDto body) {
		return tax.updateDividend(authentication.getName(), id, body);
	}

	@DeleteMapping("/dividends/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteDividend(Authentication authentication, @PathVariable Long id) {
		tax.deleteDividend(authentication.getName(), id);
	}

	@PostMapping("/years/{fy}/advance")
	@ResponseStatus(HttpStatus.CREATED)
	public TaxAdvanceDto createAdvance(Authentication authentication, @PathVariable String fy, @RequestBody TaxAdvanceDto body) {
		return tax.createAdvance(authentication.getName(), fy, body);
	}

	@PutMapping("/advance/{id}")
	public TaxAdvanceDto updateAdvance(Authentication authentication, @PathVariable Long id, @RequestBody TaxAdvanceDto body) {
		return tax.updateAdvance(authentication.getName(), id, body);
	}

	@DeleteMapping("/advance/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteAdvance(Authentication authentication, @PathVariable Long id) {
		tax.deleteAdvance(authentication.getName(), id);
	}

	@PostMapping("/years/{fy}/other-income")
	@ResponseStatus(HttpStatus.CREATED)
	public TaxOtherIncomeDto createOther(Authentication authentication, @PathVariable String fy, @RequestBody TaxOtherIncomeDto body) {
		return tax.createOther(authentication.getName(), fy, body);
	}

	@PutMapping("/other-income/{id}")
	public TaxOtherIncomeDto updateOther(Authentication authentication, @PathVariable Long id, @RequestBody TaxOtherIncomeDto body) {
		return tax.updateOther(authentication.getName(), id, body);
	}

	@DeleteMapping("/other-income/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteOther(Authentication authentication, @PathVariable Long id) {
		tax.deleteOther(authentication.getName(), id);
	}

	@PutMapping("/rules/{fy}")
	public TaxFyRuleDto saveRule(Authentication authentication, @PathVariable String fy, @RequestBody TaxFyRuleDto body) {
		return tax.saveRule(authentication.getName(), fy, body);
	}

	@GetMapping("/export")
	public TaxDocumentDto export(Authentication authentication) {
		return tax.document(authentication.getName());
	}

	@PostMapping("/backup")
	public TaxDocumentDto backup(Authentication authentication, @RequestBody TaxDocumentDto body) {
		return tax.replaceFromBackup(authentication.getName(), body);
	}
}
