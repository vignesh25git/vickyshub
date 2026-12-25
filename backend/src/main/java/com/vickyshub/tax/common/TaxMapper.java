package com.vickyshub.tax.common;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.vickyshub.tax.advance.TaxAdvanceDto;
import com.vickyshub.tax.advance.TaxAdvancePayment;
import com.vickyshub.tax.deduction.TaxDeduction;
import com.vickyshub.tax.deduction.TaxDeductionDto;
import com.vickyshub.tax.definition.TaxDefinition;
import com.vickyshub.tax.definition.TaxDefinitionDto;
import com.vickyshub.tax.dividend.TaxDividend;
import com.vickyshub.tax.dividend.TaxDividendDto;
import com.vickyshub.tax.earning.TaxMonthDto;
import com.vickyshub.tax.earning.TaxMonthEarning;
import com.vickyshub.tax.holding.TaxHolding;
import com.vickyshub.tax.holding.TaxHoldingDto;
import com.vickyshub.tax.income.TaxOtherIncome;
import com.vickyshub.tax.income.TaxOtherIncomeDto;
import com.vickyshub.tax.property.TaxProperty;
import com.vickyshub.tax.property.TaxPropertyDto;
import com.vickyshub.tax.rule.TaxFyRule;
import com.vickyshub.tax.rule.TaxFyRuleDto;
import com.vickyshub.tax.rule.TaxRebateDto;
import com.vickyshub.tax.rule.TaxSlabDto;
import com.vickyshub.tax.sale.TaxSale;
import com.vickyshub.tax.sale.TaxSaleDto;
import com.vickyshub.tax.year.TaxExtraDto;
import com.vickyshub.tax.year.TaxYear;
import com.vickyshub.tax.year.TaxYearDto;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Component
public class TaxMapper {

	static final List<String> C80 = List.of(
			"pf", "vpf", "ppf", "ssa", "nsc", "nscInt", "lic", "ulip", "tuition", "elss", "pension", "fd", "hlPrincipal", "npsCcd1");
	static final List<String> VIA = List.of("medPrem", "medSr", "disabled", "medTreat");
	static final List<String> CCD = List.of("nps1b", "nps2");
	static final List<String> DEF = List.of(
			"basic", "hra", "special", "conveyance", "medical", "payout", "arrears", "food", "incentive", "pf", "vpf");

	private final ObjectMapper mapper;

	public TaxMapper(ObjectMapper mapper) {
		this.mapper = mapper;
	}

	public TaxYearDto year(
			TaxYear year,
			List<TaxMonthEarning> months,
			List<TaxDefinition> definitions,
			List<TaxDeduction> deductions,
			List<TaxProperty> properties,
			List<TaxSale> sales,
			List<TaxDividend> dividends,
			List<TaxAdvancePayment> advances,
			List<TaxOtherIncome> otherIncome) {
		return new TaxYearDto(
				year.getRegime(),
				nvl(year.getEmployer()),
				year.isMetro(),
				year.isFoodAddToGross(),
				year.isPtDeduct(),
				year.getActualTill(),
				year.getTakeHomeMonth(),
				year.isPropsSeeded(),
				new TaxExtraDto(year.getRentPaid(), year.getEduLoan(), year.getDonation(), year.getHouseLoanPrev(), year.getProfTax()),
				readMap(year.getEarnCols()),
				months.stream().map(this::month).toList(),
				definitionMap(definitions),
				deductionMap(deductions, "c80", C80, false),
				deductionMap(deductions, "via", VIA, true),
				deductionMap(deductions, "ccd", CCD, true),
				properties.stream().map(this::property).toList(),
				sales.stream().map(this::sale).toList(),
				dividends.stream().map(this::dividend).toList(),
				advances.stream().map(this::advance).toList(),
				otherIncome.stream().map(this::other).toList(),
				readSlabs(year.getNewSlabs()),
				readSlabs(year.getOldSlabs()),
				year.getStdNew(),
				year.getStdOld(),
				year.getFoodCap(),
				year.getFoodNew());
	}

	public TaxMonthDto month(TaxMonthEarning row) {
		return new TaxMonthDto(row.getBasic(), row.getHra(), row.getSpecial(), row.getConveyance(), row.getMedical(),
				row.getPayout(), row.getArrears(), row.getFood(), row.getPf(), row.getVpf(), row.getPt(), row.getIt(),
				row.getHraEx(), row.getFoodEx());
	}

	public TaxPropertyDto property(TaxProperty row) {
		return new TaxPropertyDto(row.getId(), row.getName(), row.getPropType(), row.getRent(), row.getMuni(),
				row.isHasLoan(), row.getInterest(), row.getPrincipal(), row.isInCalc());
	}

	public TaxHoldingDto holding(TaxHolding row) {
		return new TaxHoldingDto(row.getCode(), nvl(row.getHoldType()), row.getName(), dateText(row.getBuyDate()),
				row.getQty(), row.getPrice(), row.getCharges(), row.getFmv());
	}

	public TaxSaleDto sale(TaxSale row) {
		return new TaxSaleDto(row.getId(), nvl(row.getLotCode()), dateText(row.getBuyDate()), dateText(row.getSaleDate()),
				nvl(row.getName()), row.getQty(), row.getSaleAmount(), row.getCost(), nvl(row.getKind()));
	}

	public TaxDividendDto dividend(TaxDividend row) {
		return new TaxDividendDto(row.getId(), nvl(row.getSource()), row.getAmount());
	}

	public TaxAdvanceDto advance(TaxAdvancePayment row) {
		return new TaxAdvanceDto(row.getId(), row.getDueLabel(), row.getAmount(), nvl(row.getNote()));
	}

	public TaxOtherIncomeDto other(TaxOtherIncome row) {
		return new TaxOtherIncomeDto(row.getId(), row.getName(), row.getAmount(), row.isTta());
	}

	public TaxFyRuleDto rule(TaxFyRule rule) {
		TaxRebateDto rebateNew = rule.getRebateNewLimit() == null && rule.getRebateNewMax() == null
				? null : new TaxRebateDto(num(rule.getRebateNewLimit()), num(rule.getRebateNewMax()));
		TaxRebateDto rebateOld = rule.getRebateOldLimit() == null && rule.getRebateOldMax() == null
				? null : new TaxRebateDto(num(rule.getRebateOldLimit()), num(rule.getRebateOldMax()));
		return new TaxFyRuleDto(rule.getLabel(), rule.getStartYear(), rule.getStdNew(), rule.getStdOld(),
				rebateNew, rebateOld, rule.getFoodCap(), rule.getFoodNew(), rule.getStcgEq(), rule.getLtcgEq(),
				rule.getLtcgEx(), rule.getLtcgOt(), readSlabs(rule.getNewSlabs()), readSlabs(rule.getOldSlabs()));
	}

	public String json(Object value) {
		if (value == null) {
			return null;
		}
		return mapper.writeValueAsString(value);
	}

	public BigDecimal money(BigDecimal value) {
		return value == null ? BigDecimal.ZERO : value;
	}

	public String nvl(String value) {
		return value == null ? "" : value;
	}

	public String dateText(LocalDate date) {
		return date == null ? "" : date.toString();
	}

	public LocalDate date(String value) {
		if (value == null || value.length() < 10) {
			return null;
		}
		try {
			return LocalDate.parse(value.substring(0, 10));
		}
		catch (Exception ex) {
			return null;
		}
	}

	private Map<String, TaxDefinitionDto> definitionMap(List<TaxDefinition> rows) {
		Map<String, TaxDefinitionDto> map = new LinkedHashMap<>();
		for (TaxDefinition row : rows) {
			map.put(row.getComponent(), new TaxDefinitionDto(row.getMonthly(), row.getAnnual(), nvl(row.getComment())));
		}
		return map;
	}

	private Map<String, TaxDeductionDto> deductionMap(List<TaxDeduction> rows, String section, List<String> keys, boolean pe) {
		Map<String, TaxDeductionDto> found = new LinkedHashMap<>();
		for (TaxDeduction row : rows) {
			if (!section.equals(row.getSection())) {
				continue;
			}
			found.put(row.getItemKey(), new TaxDeductionDto(row.getAmountA(), row.getAmountD(), pe ? row.getAmountPe() : null));
		}
		Map<String, TaxDeductionDto> map = new LinkedHashMap<>();
		for (String key : keys) {
			map.put(key, found.getOrDefault(key, pe
					? new TaxDeductionDto(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
					: new TaxDeductionDto(BigDecimal.ZERO, BigDecimal.ZERO, null)));
		}
		found.forEach(map::putIfAbsent);
		return map;
	}

	private Map<String, Boolean> readMap(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return mapper.readValue(value, new TypeReference<Map<String, Boolean>>() {
			});
		}
		catch (Exception ex) {
			return null;
		}
	}

	private List<TaxSlabDto> readSlabs(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return mapper.readValue(value, new TypeReference<List<TaxSlabDto>>() {
			});
		}
		catch (Exception ex) {
			return new ArrayList<>();
		}
	}

	private Double num(BigDecimal value) {
		return value == null ? null : value.doubleValue();
	}
}
