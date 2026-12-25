package com.vickyshub.tax.common;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.service.UserService;
import com.vickyshub.tax.advance.TaxAdvanceDto;
import com.vickyshub.tax.advance.TaxAdvancePayment;
import com.vickyshub.tax.advance.TaxAdvancePaymentRepository;
import com.vickyshub.tax.dashboard.TaxDashboardDto;
import com.vickyshub.tax.deduction.TaxDeduction;
import com.vickyshub.tax.deduction.TaxDeductionDto;
import com.vickyshub.tax.deduction.TaxDeductionRepository;
import com.vickyshub.tax.deduction.TaxDeductionsViewDto;
import com.vickyshub.tax.definition.TaxDefinition;
import com.vickyshub.tax.definition.TaxDefinitionDto;
import com.vickyshub.tax.definition.TaxDefinitionRepository;
import com.vickyshub.tax.dividend.TaxDividend;
import com.vickyshub.tax.dividend.TaxDividendDto;
import com.vickyshub.tax.dividend.TaxDividendRepository;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.earning.TaxMonthDto;
import com.vickyshub.tax.earning.TaxMonthEarning;
import com.vickyshub.tax.earning.TaxMonthEarningRepository;
import com.vickyshub.tax.holding.TaxHolding;
import com.vickyshub.tax.holding.TaxHoldingDto;
import com.vickyshub.tax.holding.TaxHoldingRepository;
import com.vickyshub.tax.income.TaxOtherIncome;
import com.vickyshub.tax.income.TaxOtherIncomeDto;
import com.vickyshub.tax.income.TaxOtherIncomeRepository;
import com.vickyshub.tax.property.TaxProperty;
import com.vickyshub.tax.property.TaxPropertyDto;
import com.vickyshub.tax.property.TaxPropertyRepository;
import com.vickyshub.tax.rule.TaxFyRule;
import com.vickyshub.tax.rule.TaxFyRuleDto;
import com.vickyshub.tax.rule.TaxFyRuleRepository;
import com.vickyshub.tax.sale.TaxSale;
import com.vickyshub.tax.sale.TaxSaleDto;
import com.vickyshub.tax.sale.TaxSaleRepository;
import com.vickyshub.tax.setting.TaxSetting;
import com.vickyshub.tax.setting.TaxSettingRepository;
import com.vickyshub.tax.setting.TaxSettingsDto;
import com.vickyshub.tax.year.TaxExtraDto;
import com.vickyshub.tax.year.TaxYear;
import com.vickyshub.tax.year.TaxYearDto;
import com.vickyshub.tax.year.TaxYearRepository;

import jakarta.persistence.EntityManager;

@Service
public class TaxService {

	private final UserService users;
	private final EntityManager entityManager;
	private final TaxMapper mapper;
	private final TaxSettingRepository settings;
	private final TaxFyRuleRepository rules;
	private final TaxYearRepository years;
	private final TaxMonthEarningRepository months;
	private final TaxDefinitionRepository definitions;
	private final TaxDeductionRepository deductions;
	private final TaxPropertyRepository properties;
	private final TaxHoldingRepository holdings;
	private final TaxSaleRepository sales;
	private final TaxDividendRepository dividends;
	private final TaxAdvancePaymentRepository advances;
	private final TaxOtherIncomeRepository otherIncome;

	public TaxService(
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

	public boolean hasRows(Long userId) {
		return years.countByUserId(userId) > 0 || holdings.countByUserId(userId) > 0;
	}

	public TaxDocumentDto document(String username) {
		return documentFor(userId(username));
	}

	public TaxComputeDto compute(String username, String fy) {
		return TaxCalc.compute(document(username), fy);
	}

	public TaxDashboardDto dashboard(String username) {
		return TaxCalc.dashboard(document(username));
	}

	public TaxYearDto year(String username, String fy) {
		TaxYearDto year = document(username).years().get(fy);
		return year == null ? emptyYear() : year;
	}

	public List<TaxMonthDto> earnings(String username, String fy) {
		return year(username, fy).months();
	}

	public TaxDeductionsViewDto deductions(String username, String fy) {
		TaxYearDto year = year(username, fy);
		return new TaxDeductionsViewDto(year.c80(), year.via(), year.ccd());
	}

	public List<TaxPropertyDto> properties(String username, String fy) {
		return year(username, fy).props();
	}

	public List<TaxAdvanceDto> advance(String username, String fy) {
		return year(username, fy).advance();
	}

	public List<TaxHoldingDto> holdings(String username) {
		return document(username).holdings();
	}

	public List<TaxSaleDto> sales(String username, String fy) {
		return year(username, fy).sales();
	}

	public List<TaxOtherIncomeDto> otherIncome(String username, String fy) {
		return year(username, fy).otherIncome();
	}

	public TaxSettingsDto settings(String username) {
		return new TaxSettingsDto(document(username).fy());
	}

	@Transactional
	public TaxSettingsDto saveSettings(String username, TaxSettingsDto dto) {
		Long userId = userId(username);
		TaxSetting setting = settings.findById(userId).orElseGet(TaxSetting::new);
		setting.setUserId(userId);
		setting.setCurrentFy(or(dto == null ? null : dto.fy(), "2026-27"));
		settings.save(setting);
		return settings(username);
	}

	@Transactional
	public TaxYearDto saveYear(String username, String fy, TaxYearDto dto) {
		Long userId = userId(username);
		TaxYear year = years.findByUserIdAndFyKey(userId, fy).orElseGet(TaxYear::new);
		year.setUserId(userId);
		year.setFyKey(fy);
		applyYear(year, dto);
		years.save(year);
		return year(username, fy);
	}

	@Transactional
	public TaxMonthDto saveMonth(String username, String fy, int index, TaxMonthDto dto) {
		TaxYear year = requireYear(username, fy);
		TaxMonthEarning row = months.findByYearIdAndMonthIndex(year.getId(), index).orElseGet(TaxMonthEarning::new);
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		row.setMonthIndex(index);
		applyMonth(row, dto);
		months.save(row);
		return mapper.month(row);
	}

	@Transactional
	public TaxDefinitionDto saveDefinition(String username, String fy, String component, TaxDefinitionDto dto) {
		TaxYear year = requireYear(username, fy);
		TaxDefinition row = definitions.findByYearIdAndComponent(year.getId(), component).orElseGet(TaxDefinition::new);
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		row.setComponent(component);
		row.setMonthly(mapper.money(dto == null ? null : dto.monthly()));
		row.setAnnual(mapper.money(dto == null ? null : dto.annual()));
		row.setComment(dto == null ? null : dto.comment());
		definitions.save(row);
		return new TaxDefinitionDto(row.getMonthly(), row.getAnnual(), mapper.nvl(row.getComment()));
	}

	@Transactional
	public TaxDeductionDto saveDeduction(String username, String fy, String section, String key, TaxDeductionDto dto) {
		TaxYear year = requireYear(username, fy);
		TaxDeduction row = deductions.findByYearIdAndSectionAndItemKey(year.getId(), section, key).orElseGet(TaxDeduction::new);
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		row.setSection(section);
		row.setItemKey(key);
		row.setAmountA(mapper.money(dto == null ? null : dto.a()));
		row.setAmountD(mapper.money(dto == null ? null : dto.d()));
		row.setAmountPe(mapper.money(dto == null ? null : dto.pe()));
		deductions.save(row);
		boolean pe = !"c80".equals(section);
		return new TaxDeductionDto(row.getAmountA(), row.getAmountD(), pe ? row.getAmountPe() : null);
	}

	@Transactional
	public TaxPropertyDto createProperty(String username, String fy, TaxPropertyDto dto) {
		TaxYear year = requireYear(username, fy);
		TaxProperty row = new TaxProperty();
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		applyProperty(row, dto);
		return mapper.property(properties.save(row));
	}

	@Transactional
	public TaxPropertyDto updateProperty(String username, Long id, TaxPropertyDto dto) {
		TaxProperty row = properties.findByUserIdAndId(userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Property not found"));
		applyProperty(row, dto);
		return mapper.property(properties.save(row));
	}

	@Transactional
	public void deleteProperty(String username, Long id) {
		TaxProperty row = properties.findByUserIdAndId(userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Property not found"));
		properties.delete(row);
	}

	@Transactional
	public TaxHoldingDto createHolding(String username, TaxHoldingDto dto) {
		Long userId = userId(username);
		TaxHolding row = new TaxHolding();
		row.setUserId(userId);
		applyHolding(row, dto, true);
		return mapper.holding(holdings.save(row));
	}

	@Transactional
	public TaxHoldingDto updateHolding(String username, String code, TaxHoldingDto dto) {
		TaxHolding row = holdings.findByUserIdAndCode(userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Holding not found"));
		applyHolding(row, dto, false);
		return mapper.holding(holdings.save(row));
	}

	@Transactional
	public void deleteHolding(String username, String code) {
		TaxHolding row = holdings.findByUserIdAndCode(userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Holding not found"));
		holdings.delete(row);
	}

	@Transactional
	public TaxSaleDto createSale(String username, String fy, TaxSaleDto dto) {
		TaxYear year = requireYear(username, fy);
		TaxSale row = new TaxSale();
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		applySale(row, dto);
		return mapper.sale(sales.save(row));
	}

	@Transactional
	public TaxSaleDto updateSale(String username, Long id, TaxSaleDto dto) {
		TaxSale row = sales.findByUserIdAndId(userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sale not found"));
		applySale(row, dto);
		return mapper.sale(sales.save(row));
	}

	@Transactional
	public void deleteSale(String username, Long id) {
		TaxSale row = sales.findByUserIdAndId(userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sale not found"));
		sales.delete(row);
	}

	@Transactional
	public TaxDividendDto createDividend(String username, String fy, TaxDividendDto dto) {
		TaxYear year = requireYear(username, fy);
		TaxDividend row = new TaxDividend();
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		applyDividend(row, dto);
		return mapper.dividend(dividends.save(row));
	}

	@Transactional
	public TaxDividendDto updateDividend(String username, Long id, TaxDividendDto dto) {
		TaxDividend row = dividends.findByUserIdAndId(userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Dividend not found"));
		applyDividend(row, dto);
		return mapper.dividend(dividends.save(row));
	}

	@Transactional
	public void deleteDividend(String username, Long id) {
		TaxDividend row = dividends.findByUserIdAndId(userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Dividend not found"));
		dividends.delete(row);
	}

	@Transactional
	public TaxAdvanceDto createAdvance(String username, String fy, TaxAdvanceDto dto) {
		TaxYear year = requireYear(username, fy);
		TaxAdvancePayment row = new TaxAdvancePayment();
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		row.setSortOrder(advances.findByYearIdOrderBySortOrderAsc(year.getId()).size());
		applyAdvance(row, dto);
		return mapper.advance(advances.save(row));
	}

	@Transactional
	public TaxAdvanceDto updateAdvance(String username, Long id, TaxAdvanceDto dto) {
		TaxAdvancePayment row = advances.findByUserIdAndId(userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Advance tax not found"));
		applyAdvance(row, dto);
		return mapper.advance(advances.save(row));
	}

	@Transactional
	public void deleteAdvance(String username, Long id) {
		TaxAdvancePayment row = advances.findByUserIdAndId(userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Advance tax not found"));
		advances.delete(row);
	}

	@Transactional
	public TaxOtherIncomeDto createOther(String username, String fy, TaxOtherIncomeDto dto) {
		TaxYear year = requireYear(username, fy);
		TaxOtherIncome row = new TaxOtherIncome();
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		row.setSortOrder(otherIncome.findByYearIdOrderBySortOrderAsc(year.getId()).size());
		applyOther(row, dto);
		return mapper.other(otherIncome.save(row));
	}

	@Transactional
	public TaxOtherIncomeDto updateOther(String username, Long id, TaxOtherIncomeDto dto) {
		TaxOtherIncome row = otherIncome.findByUserIdAndId(userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Other income not found"));
		applyOther(row, dto);
		return mapper.other(otherIncome.save(row));
	}

	@Transactional
	public void deleteOther(String username, Long id) {
		TaxOtherIncome row = otherIncome.findByUserIdAndId(userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Other income not found"));
		otherIncome.delete(row);
	}

	@Transactional
	public TaxFyRuleDto saveRule(String username, String fy, TaxFyRuleDto dto) {
		Long userId = userId(username);
		TaxFyRule rule = rules.findByUserIdAndFyKey(userId, fy).orElseGet(TaxFyRule::new);
		rule.setUserId(userId);
		rule.setFyKey(fy);
		applyRule(rule, dto);
		return mapper.rule(rules.save(rule));
	}

	@Transactional
	public TaxDocumentDto replaceFromBackup(String username, TaxDocumentDto root) {
		migrate(username, root);
		return document(username);
	}

	@Transactional
	public void migrate(String username, TaxDocumentDto root) {
		Long userId = userId(username);
		clear(userId);
		if (root == null) {
			return;
		}
		TaxSetting setting = new TaxSetting();
		setting.setUserId(userId);
		setting.setCurrentFy(or(root.fy(), "2026-27"));
		settings.save(setting);
		if (root.extraYears() != null) {
			root.extraYears().forEach((fy, rule) -> saveRule(username, fy, rule));
		}
		if (root.years() != null) {
			root.years().forEach((fy, year) -> saveYearTree(username, fy, year));
		}
		if (root.holdings() != null) {
			for (TaxHoldingDto holding : root.holdings()) {
				createHolding(username, holding);
			}
		}
	}

	private void saveYearTree(String username, String fy, TaxYearDto dto) {
		saveYear(username, fy, dto);
		if (dto.months() != null) {
			int index = 0;
			for (TaxMonthDto month : dto.months()) {
				saveMonth(username, fy, index++, month);
			}
		}
		if (dto.def() != null) {
			dto.def().forEach((component, item) -> saveDefinition(username, fy, component, item));
		}
		saveDeductionSection(username, fy, "c80", dto.c80());
		saveDeductionSection(username, fy, "via", dto.via());
		saveDeductionSection(username, fy, "ccd", dto.ccd());
		if (dto.props() != null) {
			for (TaxPropertyDto prop : dto.props()) {
				createProperty(username, fy, prop);
			}
		}
		if (dto.sales() != null) {
			for (TaxSaleDto sale : dto.sales()) {
				createSale(username, fy, sale);
			}
		}
		if (dto.dividends() != null) {
			for (TaxDividendDto dividend : dto.dividends()) {
				createDividend(username, fy, dividend);
			}
		}
		if (dto.advance() != null) {
			for (TaxAdvanceDto advance : dto.advance()) {
				createAdvance(username, fy, advance);
			}
		}
		if (dto.otherIncome() != null) {
			for (TaxOtherIncomeDto other : dto.otherIncome()) {
				createOther(username, fy, other);
			}
		}
	}

	private void saveDeductionSection(String username, String fy, String section, Map<String, TaxDeductionDto> rows) {
		if (rows == null) {
			return;
		}
		rows.forEach((key, item) -> saveDeduction(username, fy, section, key, item));
	}

	private TaxDocumentDto documentFor(Long userId) {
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

	private void clear(Long userId) {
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

	private TaxYear requireYear(String username, String fy) {
		return years.findByUserIdAndFyKey(userId(username), fy)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tax year not found"));
	}

	private void applyYear(TaxYear year, TaxYearDto dto) {
		TaxYearDto src = dto == null ? emptyYear() : dto;
		year.setRegime(or(src.regime(), "new"));
		year.setEmployer(or(src.employer(), "Employer"));
		year.setMetro(Boolean.TRUE.equals(src.metro()));
		year.setFoodAddToGross(Boolean.TRUE.equals(src.foodAddToGross()));
		year.setPtDeduct(src.ptDeduct() == null || src.ptDeduct());
		year.setActualTill(src.actualTill());
		year.setTakeHomeMonth(src.takeHomeMonth() == null ? 0 : src.takeHomeMonth());
		TaxExtraDto extra = src.extra() == null
				? new TaxExtraDto(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
				: src.extra();
		year.setRentPaid(mapper.money(extra.rentPaid()));
		year.setEduLoan(mapper.money(extra.eduLoan()));
		year.setDonation(mapper.money(extra.donation()));
		year.setHouseLoanPrev(mapper.money(extra.houseLoanPrev()));
		year.setProfTax(mapper.money(extra.profTax()));
		year.setEarnCols(mapper.json(src.earnCols()));
		year.setPropsSeeded(Boolean.TRUE.equals(src.propsSeeded()));
		year.setNewSlabs(mapper.json(src.newSlabs()));
		year.setOldSlabs(mapper.json(src.oldSlabs()));
		year.setStdNew(src.stdNew());
		year.setStdOld(src.stdOld());
		year.setFoodCap(src.foodCap());
		year.setFoodNew(src.foodNew());
	}

	private void applyMonth(TaxMonthEarning row, TaxMonthDto dto) {
		TaxMonthDto src = dto == null ? new TaxMonthDto(null, null, null, null, null, null, null, null, null, null, null, null, null, null) : dto;
		row.setBasic(mapper.money(src.basic()));
		row.setHra(mapper.money(src.hra()));
		row.setSpecial(mapper.money(src.special()));
		row.setConveyance(mapper.money(src.conveyance()));
		row.setMedical(mapper.money(src.medical()));
		row.setPayout(mapper.money(src.payout()));
		row.setArrears(mapper.money(src.arrears()));
		row.setFood(mapper.money(src.food()));
		row.setPf(mapper.money(src.pf()));
		row.setVpf(mapper.money(src.vpf()));
		row.setPt(mapper.money(src.pt()));
		row.setIt(mapper.money(src.it()));
		row.setHraEx(mapper.money(src.hraEx()));
		row.setFoodEx(mapper.money(src.foodEx()));
	}

	private void applyProperty(TaxProperty row, TaxPropertyDto dto) {
		TaxPropertyDto src = dto == null ? new TaxPropertyDto(null, "Property", "let", null, null, false, null, null, true) : dto;
		row.setName(or(src.name(), "Property"));
		row.setPropType(or(src.type(), "let"));
		row.setRent(mapper.money(src.rent()));
		row.setMuni(mapper.money(src.muni()));
		row.setHasLoan(Boolean.TRUE.equals(src.hasLoan()));
		row.setInterest(mapper.money(src.interest()));
		row.setPrincipal(mapper.money(src.principal()));
		row.setInCalc(src.inCalc() == null || src.inCalc());
	}

	private void applyHolding(TaxHolding row, TaxHoldingDto dto, boolean creating) {
		TaxHoldingDto src = dto == null ? new TaxHoldingDto(null, "", "Holding", "", null, null, null, null) : dto;
		if (creating) {
			row.setCode(or(src.id(), Long.toString(System.nanoTime(), 36)));
		}
		row.setHoldType(src.type());
		row.setName(or(src.name(), "Holding"));
		row.setBuyDate(mapper.date(src.date()));
		row.setQty(mapper.money(src.qty()));
		row.setPrice(mapper.money(src.price()));
		row.setCharges(mapper.money(src.charges()));
		row.setFmv(mapper.money(src.fmv()));
	}

	private void applySale(TaxSale row, TaxSaleDto dto) {
		TaxSaleDto src = dto == null ? new TaxSaleDto(null, "", "", "", "", null, null, null, "") : dto;
		row.setLotCode(src.lotId());
		row.setBuyDate(mapper.date(src.buyDate()));
		row.setSaleDate(mapper.date(src.date()));
		row.setName(src.name());
		row.setQty(mapper.money(src.qty()));
		row.setSaleAmount(mapper.money(src.sale()));
		row.setCost(mapper.money(src.cost()));
		row.setKind(src.kind());
	}

	private void applyDividend(TaxDividend row, TaxDividendDto dto) {
		row.setSource(dto == null ? null : dto.source());
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
	}

	private void applyAdvance(TaxAdvancePayment row, TaxAdvanceDto dto) {
		row.setDueLabel(or(dto == null ? null : dto.due(), "Advance"));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setNote(dto == null ? null : dto.note());
	}

	private void applyOther(TaxOtherIncome row, TaxOtherIncomeDto dto) {
		row.setName(or(dto == null ? null : dto.name(), "Other income"));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setTta(dto != null && Boolean.TRUE.equals(dto.tta()));
	}

	private void applyRule(TaxFyRule rule, TaxFyRuleDto dto) {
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
		rule.setNewSlabs(mapper.json(dto.newSlabs()));
		rule.setOldSlabs(mapper.json(dto.oldSlabs()));
	}

	private TaxYearDto emptyYear() {
		return new TaxYearDto("new", "", false, false, true, null, 0, false,
				new TaxExtraDto(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
				Map.of(), List.of(), Map.of(), Map.of(), Map.of(), Map.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
				null, null, null, null, null, null);
	}

	private Long userId(String username) {
		return users.requireByUsername(username).getId();
	}

	private String or(String value, String fallback) {
		return value == null || value.isBlank() ? fallback : value;
	}
}
