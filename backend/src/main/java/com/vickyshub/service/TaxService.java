package com.vickyshub.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.entity.TaxAdvancePayment;
import com.vickyshub.entity.TaxDeduction;
import com.vickyshub.entity.TaxDefinition;
import com.vickyshub.entity.TaxDividend;
import com.vickyshub.entity.TaxFyRule;
import com.vickyshub.entity.TaxHolding;
import com.vickyshub.entity.TaxMonthEarning;
import com.vickyshub.entity.TaxOtherIncome;
import com.vickyshub.entity.TaxProperty;
import com.vickyshub.entity.TaxSale;
import com.vickyshub.entity.TaxSetting;
import com.vickyshub.entity.TaxYear;
import com.vickyshub.repository.TaxAdvancePaymentRepository;
import com.vickyshub.repository.TaxDeductionRepository;
import com.vickyshub.repository.TaxDefinitionRepository;
import com.vickyshub.repository.TaxDividendRepository;
import com.vickyshub.repository.TaxFyRuleRepository;
import com.vickyshub.repository.TaxHoldingRepository;
import com.vickyshub.repository.TaxMonthEarningRepository;
import com.vickyshub.repository.TaxOtherIncomeRepository;
import com.vickyshub.repository.TaxPropertyRepository;
import com.vickyshub.repository.TaxSaleRepository;
import com.vickyshub.repository.TaxSettingRepository;
import com.vickyshub.repository.TaxYearRepository;

import jakarta.persistence.EntityManager;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class TaxService {

	private static final List<String> EARN = List.of(
			"basic", "hra", "special", "conveyance", "medical", "payout", "arrears", "food", "pf", "vpf", "pt", "it", "hraEx", "foodEx");
	private static final List<String> DEF = List.of(
			"basic", "hra", "special", "conveyance", "medical", "payout", "arrears", "food", "incentive", "pf", "vpf");
	private static final List<String> C80 = List.of(
			"pf", "vpf", "ppf", "ssa", "nsc", "nscInt", "lic", "ulip", "tuition", "elss", "pension", "fd", "hlPrincipal", "npsCcd1");
	private static final List<String> VIA = List.of("medPrem", "medSr", "disabled", "medTreat");
	private static final List<String> CCD = List.of("nps1b", "nps2");

	private final UserService users;
	private final EntityManager entityManager;
	private final ObjectMapper mapper;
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
			ObjectMapper mapper,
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

	public Map<String, Object> document(String username) {
		return documentFor(userId(username));
	}

	public Map<String, Object> compute(String username, String fy) {
		return TaxCalc.compute(document(username), fy);
	}

	public Map<String, Object> dashboard(String username) {
		return TaxCalc.dashboard(document(username));
	}

	public Map<String, Object> year(String username, String fy) {
		Map<String, Object> yearsMap = TaxCalc.map(document(username).get("years"));
		Object year = yearsMap.get(fy);
		return year instanceof Map<?, ?> map ? TaxCalc.map(map) : Map.of();
	}

	public List<Map<String, Object>> holdings(String username) {
		return TaxCalc.list(document(username).get("holdings"));
	}

	@Transactional
	public Map<String, Object> replaceFromBackup(String username, JsonNode root) {
		migrate(username, root);
		return document(username);
	}

	@Transactional
	public void migrate(String username, JsonNode root) {
		Long userId = userId(username);
		clear(userId);
		if (root == null || root.isNull() || root.isEmpty()) {
			return;
		}
		TaxSetting setting = new TaxSetting();
		setting.setUserId(userId);
		setting.setCurrentFy(or(text(root, "fy"), "2026-27"));
		settings.save(setting);
		saveRules(userId, root.path("extraYears"));
		JsonNode yearNodes = root.path("years");
		if (yearNodes.isObject()) {
			yearNodes.properties().forEach(entry -> saveYear(userId, entry.getKey(), entry.getValue()));
		}
		saveHoldings(userId, root.path("holdings"));
	}

	private Map<String, Object> documentFor(Long userId) {
		Map<String, Object> doc = new LinkedHashMap<>();
		TaxSetting setting = settings.findById(userId).orElse(null);
		doc.put("fy", setting == null ? "2026-27" : setting.getCurrentFy());
		Map<String, Object> yearMap = new LinkedHashMap<>();
		for (TaxYear year : years.findByUserIdOrderByFyKeyAsc(userId)) {
			yearMap.put(year.getFyKey(), yearMap(year));
		}
		doc.put("years", yearMap);
		Map<String, Object> extra = new LinkedHashMap<>();
		for (TaxFyRule rule : rules.findByUserIdOrderByIdAsc(userId)) {
			extra.put(rule.getFyKey(), ruleMap(rule));
		}
		doc.put("extraYears", extra);
		doc.put("holdings", holdings.findByUserIdOrderByBuyDateAscIdAsc(userId).stream().map(this::holdingMap).toList());
		return doc;
	}

	private Map<String, Object> yearMap(TaxYear year) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("regime", year.getRegime());
		map.put("employer", nvl(year.getEmployer()));
		map.put("metro", year.isMetro());
		map.put("foodAddToGross", year.isFoodAddToGross());
		map.put("ptDeduct", year.isPtDeduct());
		if (year.getActualTill() != null) {
			map.put("actualTill", year.getActualTill());
		}
		map.put("takeHomeMonth", year.getTakeHomeMonth());
		map.put("propsSeeded", year.isPropsSeeded());
		Map<String, Object> extra = new LinkedHashMap<>();
		extra.put("rentPaid", year.getRentPaid());
		extra.put("eduLoan", year.getEduLoan());
		extra.put("donation", year.getDonation());
		extra.put("houseLoanPrev", year.getHouseLoanPrev());
		extra.put("profTax", year.getProfTax());
		map.put("extra", extra);
		map.put("earnCols", readJson(year.getEarnCols()));
		map.put("months", months.findByYearIdOrderByMonthIndexAsc(year.getId()).stream().map(this::monthMap).toList());
		map.put("def", definitionMap(year.getId()));
		map.put("c80", deductionMap(year.getId(), "c80", C80, false));
		map.put("via", deductionMap(year.getId(), "via", VIA, true));
		map.put("ccd", deductionMap(year.getId(), "ccd", CCD, true));
		map.put("props", properties.findByYearIdOrderByIdAsc(year.getId()).stream().map(this::propertyMap).toList());
		map.put("sales", sales.findByYearIdOrderByIdAsc(year.getId()).stream().map(this::saleMap).toList());
		map.put("dividends", dividends.findByYearIdOrderByIdAsc(year.getId()).stream().map(this::dividendMap).toList());
		map.put("advance", advances.findByYearIdOrderBySortOrderAsc(year.getId()).stream().map(this::advanceMap).toList());
		map.put("otherIncome", otherIncome.findByYearIdOrderBySortOrderAsc(year.getId()).stream().map(this::otherMap).toList());
		if (year.getNewSlabs() != null) {
			map.put("newSlabs", readJson(year.getNewSlabs()));
		}
		if (year.getOldSlabs() != null) {
			map.put("oldSlabs", readJson(year.getOldSlabs()));
		}
		if (year.getStdNew() != null) {
			map.put("stdNew", year.getStdNew());
		}
		if (year.getStdOld() != null) {
			map.put("stdOld", year.getStdOld());
		}
		if (year.getFoodCap() != null) {
			map.put("foodCap", year.getFoodCap());
		}
		if (year.getFoodNew() != null) {
			map.put("foodNew", year.getFoodNew());
		}
		return map;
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

	private void saveRules(Long userId, JsonNode extraYears) {
		if (!extraYears.isObject()) {
			return;
		}
		extraYears.properties().forEach(entry -> {
			JsonNode node = entry.getValue();
			TaxFyRule rule = new TaxFyRule();
			rule.setUserId(userId);
			rule.setFyKey(entry.getKey());
			rule.setLabel(text(node, "label"));
			rule.setStartYear(node.path("start").isNumber() ? node.path("start").asInt() : null);
			rule.setStdNew(decimalOrNull(node, "stdNew"));
			rule.setStdOld(decimalOrNull(node, "stdOld"));
			rule.setRebateNewLimit(decimalOrNull(node.path("rebateNew"), "limit"));
			rule.setRebateNewMax(decimalOrNull(node.path("rebateNew"), "max"));
			rule.setRebateOldLimit(decimalOrNull(node.path("rebateOld"), "limit"));
			rule.setRebateOldMax(decimalOrNull(node.path("rebateOld"), "max"));
			rule.setFoodCap(decimalOrNull(node, "foodCap"));
			rule.setFoodNew(node.has("foodNew") ? node.path("foodNew").asBoolean() : null);
			rule.setStcgEq(decimalOrNull(node, "stcgEq"));
			rule.setLtcgEq(decimalOrNull(node, "ltcgEq"));
			rule.setLtcgEx(decimalOrNull(node, "ltcgEx"));
			rule.setLtcgOt(decimalOrNull(node, "ltcgOt"));
			rule.setNewSlabs(jsonText(node.get("newSlabs")));
			rule.setOldSlabs(jsonText(node.get("oldSlabs")));
			rules.save(rule);
		});
	}

	private void saveYear(Long userId, String fy, JsonNode node) {
		TaxYear year = new TaxYear();
		year.setUserId(userId);
		year.setFyKey(fy);
		year.setRegime(or(text(node, "regime"), "new"));
		year.setEmployer(or(text(node, "employer"), "Employer"));
		year.setMetro(node.path("metro").asBoolean(false));
		year.setFoodAddToGross(node.path("foodAddToGross").asBoolean(false));
		year.setPtDeduct(!node.has("ptDeduct") || node.path("ptDeduct").asBoolean(true));
		year.setActualTill(node.path("actualTill").isNumber() ? node.path("actualTill").asInt() : null);
		year.setTakeHomeMonth(node.path("takeHomeMonth").asInt(0));
		JsonNode extra = node.path("extra");
		year.setRentPaid(decimal(extra, "rentPaid"));
		year.setEduLoan(decimal(extra, "eduLoan"));
		year.setDonation(decimal(extra, "donation"));
		year.setHouseLoanPrev(decimal(extra, "houseLoanPrev"));
		year.setProfTax(decimal(extra, "profTax"));
		year.setEarnCols(jsonText(node.get("earnCols")));
		year.setPropsSeeded(node.path("propsSeeded").asBoolean(false));
		year.setNewSlabs(jsonText(node.get("newSlabs")));
		year.setOldSlabs(jsonText(node.get("oldSlabs")));
		year.setStdNew(decimalOrNull(node, "stdNew"));
		year.setStdOld(decimalOrNull(node, "stdOld"));
		year.setFoodCap(decimalOrNull(node, "foodCap"));
		year.setFoodNew(node.has("foodNew") ? node.path("foodNew").asBoolean() : null);
		years.save(year);
		saveMonths(userId, year.getId(), node.path("months"));
		saveDefinitions(userId, year.getId(), node.path("def"));
		saveDeductions(userId, year.getId(), "c80", node.path("c80"), false);
		saveDeductions(userId, year.getId(), "via", node.path("via"), true);
		saveDeductions(userId, year.getId(), "ccd", node.path("ccd"), true);
		saveProperties(userId, year.getId(), node.path("props"));
		saveSales(userId, year.getId(), node.path("sales"));
		saveDividends(userId, year.getId(), node.path("dividends"));
		saveAdvances(userId, year.getId(), node.path("advance"));
		saveOther(userId, year.getId(), node.path("otherIncome"));
	}

	private void saveMonths(Long userId, Long yearId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		int index = 0;
		for (JsonNode node : list) {
			TaxMonthEarning row = new TaxMonthEarning();
			row.setUserId(userId);
			row.setYearId(yearId);
			row.setMonthIndex(index++);
			row.setBasic(decimal(node, "basic"));
			row.setHra(decimal(node, "hra"));
			row.setSpecial(decimal(node, "special"));
			row.setConveyance(decimal(node, "conveyance"));
			row.setMedical(decimal(node, "medical"));
			row.setPayout(decimal(node, "payout"));
			row.setArrears(decimal(node, "arrears"));
			row.setFood(decimal(node, "food"));
			row.setPf(decimal(node, "pf"));
			row.setVpf(decimal(node, "vpf"));
			row.setPt(decimal(node, "pt"));
			row.setIt(decimal(node, "it"));
			row.setHraEx(decimal(node, "hraEx"));
			row.setFoodEx(decimal(node, "foodEx"));
			months.save(row);
		}
	}

	private void saveDefinitions(Long userId, Long yearId, JsonNode node) {
		if (!node.isObject()) {
			return;
		}
		for (String key : DEF) {
			JsonNode item = node.path(key);
			if (!item.isObject()) {
				continue;
			}
			TaxDefinition row = new TaxDefinition();
			row.setUserId(userId);
			row.setYearId(yearId);
			row.setComponent(key);
			row.setMonthly(decimal(item, "monthly"));
			row.setAnnual(decimal(item, "annual"));
			row.setComment(text(item, "comment"));
			definitions.save(row);
		}
	}

	private void saveDeductions(Long userId, Long yearId, String section, JsonNode node, boolean pe) {
		if (!node.isObject()) {
			return;
		}
		node.properties().forEach(entry -> {
			TaxDeduction row = new TaxDeduction();
			row.setUserId(userId);
			row.setYearId(yearId);
			row.setSection(section);
			row.setItemKey(entry.getKey());
			row.setAmountA(decimal(entry.getValue(), "a"));
			row.setAmountD(decimal(entry.getValue(), "d"));
			row.setAmountPe(pe ? decimal(entry.getValue(), "pe") : BigDecimal.ZERO);
			deductions.save(row);
		});
	}

	private void saveProperties(Long userId, Long yearId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		for (JsonNode node : list) {
			TaxProperty row = new TaxProperty();
			row.setUserId(userId);
			row.setYearId(yearId);
			row.setName(or(text(node, "name"), "Property"));
			row.setPropType(or(text(node, "type"), "let"));
			row.setRent(decimal(node, "rent"));
			row.setMuni(decimal(node, "muni"));
			row.setHasLoan(node.path("hasLoan").asBoolean(false));
			row.setInterest(decimal(node, "interest"));
			row.setPrincipal(decimal(node, "principal"));
			row.setInCalc(!node.has("inCalc") || node.path("inCalc").asBoolean(true));
			properties.save(row);
		}
	}

	private void saveSales(Long userId, Long yearId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		for (JsonNode node : list) {
			TaxSale row = new TaxSale();
			row.setUserId(userId);
			row.setYearId(yearId);
			row.setLotCode(text(node, "lotId"));
			row.setBuyDate(date(text(node, "buyDate")));
			row.setSaleDate(date(text(node, "date")));
			row.setName(text(node, "name"));
			row.setQty(decimal(node, "qty"));
			row.setSaleAmount(decimal(node, "sale"));
			row.setCost(decimal(node, "cost"));
			row.setKind(text(node, "kind"));
			sales.save(row);
		}
	}

	private void saveDividends(Long userId, Long yearId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		for (JsonNode node : list) {
			TaxDividend row = new TaxDividend();
			row.setUserId(userId);
			row.setYearId(yearId);
			row.setSource(text(node, "source"));
			row.setAmount(decimal(node, "amount"));
			dividends.save(row);
		}
	}

	private void saveAdvances(Long userId, Long yearId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		int order = 0;
		for (JsonNode node : list) {
			TaxAdvancePayment row = new TaxAdvancePayment();
			row.setUserId(userId);
			row.setYearId(yearId);
			row.setDueLabel(or(text(node, "due"), "Advance"));
			row.setAmount(decimal(node, "amount"));
			row.setNote(text(node, "note"));
			row.setSortOrder(order++);
			advances.save(row);
		}
	}

	private void saveOther(Long userId, Long yearId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		int order = 0;
		for (JsonNode node : list) {
			TaxOtherIncome row = new TaxOtherIncome();
			row.setUserId(userId);
			row.setYearId(yearId);
			row.setName(or(text(node, "name"), "Other income"));
			row.setAmount(decimal(node, "amount"));
			row.setTta(node.path("tta").asBoolean(false));
			row.setSortOrder(order++);
			otherIncome.save(row);
		}
	}

	private void saveHoldings(Long userId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		for (JsonNode node : list) {
			TaxHolding row = new TaxHolding();
			row.setUserId(userId);
			row.setCode(or(text(node, "id"), Long.toString(System.nanoTime(), 36)));
			row.setHoldType(text(node, "type"));
			row.setName(or(text(node, "name"), "Holding"));
			row.setBuyDate(date(text(node, "date")));
			row.setQty(decimal(node, "qty"));
			row.setPrice(decimal(node, "price"));
			row.setCharges(decimal(node, "charges"));
			row.setFmv(decimal(node, "fmv"));
			holdings.save(row);
		}
	}

	private Map<String, Object> monthMap(TaxMonthEarning row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("basic", row.getBasic());
		map.put("hra", row.getHra());
		map.put("special", row.getSpecial());
		map.put("conveyance", row.getConveyance());
		map.put("medical", row.getMedical());
		map.put("payout", row.getPayout());
		map.put("arrears", row.getArrears());
		map.put("food", row.getFood());
		map.put("pf", row.getPf());
		map.put("vpf", row.getVpf());
		map.put("pt", row.getPt());
		map.put("it", row.getIt());
		map.put("hraEx", row.getHraEx());
		map.put("foodEx", row.getFoodEx());
		return map;
	}

	private Map<String, Object> definitionMap(Long yearId) {
		Map<String, Object> map = new LinkedHashMap<>();
		for (TaxDefinition row : definitions.findByYearIdOrderByIdAsc(yearId)) {
			Map<String, Object> item = new LinkedHashMap<>();
			item.put("monthly", row.getMonthly());
			item.put("annual", row.getAnnual());
			item.put("comment", nvl(row.getComment()));
			map.put(row.getComponent(), item);
		}
		return map;
	}

	private Map<String, Object> deductionMap(Long yearId, String section, List<String> keys, boolean pe) {
		Map<String, Map<String, Object>> found = new LinkedHashMap<>();
		for (TaxDeduction row : deductions.findByYearIdOrderByIdAsc(yearId)) {
			if (!section.equals(row.getSection())) {
				continue;
			}
			Map<String, Object> item = new LinkedHashMap<>();
			item.put("a", row.getAmountA());
			item.put("d", row.getAmountD());
			if (pe) {
				item.put("pe", row.getAmountPe());
			}
			found.put(row.getItemKey(), item);
		}
		Map<String, Object> map = new LinkedHashMap<>();
		for (String key : keys) {
			map.put(key, found.getOrDefault(key, pe ? Map.of("a", 0, "d", 0, "pe", 0) : Map.of("a", 0, "d", 0)));
		}
		found.forEach(map::putIfAbsent);
		return map;
	}

	private Map<String, Object> propertyMap(TaxProperty row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("name", row.getName());
		map.put("type", row.getPropType());
		map.put("rent", row.getRent());
		map.put("muni", row.getMuni());
		map.put("hasLoan", row.isHasLoan());
		map.put("interest", row.getInterest());
		map.put("principal", row.getPrincipal());
		map.put("inCalc", row.isInCalc());
		return map;
	}

	private Map<String, Object> holdingMap(TaxHolding row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("type", nvl(row.getHoldType()));
		map.put("name", row.getName());
		map.put("date", dateText(row.getBuyDate()));
		map.put("qty", row.getQty());
		map.put("price", row.getPrice());
		map.put("charges", row.getCharges());
		map.put("fmv", row.getFmv());
		return map;
	}

	private Map<String, Object> saleMap(TaxSale row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("lotId", nvl(row.getLotCode()));
		map.put("buyDate", dateText(row.getBuyDate()));
		map.put("date", dateText(row.getSaleDate()));
		map.put("name", nvl(row.getName()));
		map.put("qty", row.getQty());
		map.put("sale", row.getSaleAmount());
		map.put("cost", row.getCost());
		map.put("kind", nvl(row.getKind()));
		return map;
	}

	private Map<String, Object> dividendMap(TaxDividend row) {
		return Map.of("source", nvl(row.getSource()), "amount", row.getAmount());
	}

	private Map<String, Object> advanceMap(TaxAdvancePayment row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("due", row.getDueLabel());
		map.put("amount", row.getAmount());
		map.put("note", nvl(row.getNote()));
		return map;
	}

	private Map<String, Object> otherMap(TaxOtherIncome row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("name", row.getName());
		map.put("amount", row.getAmount());
		map.put("tta", row.isTta());
		return map;
	}

	private Map<String, Object> ruleMap(TaxFyRule rule) {
		Map<String, Object> map = new LinkedHashMap<>();
		if (rule.getLabel() != null) {
			map.put("label", rule.getLabel());
		}
		if (rule.getStartYear() != null) {
			map.put("start", rule.getStartYear());
		}
		if (rule.getStdNew() != null) {
			map.put("stdNew", rule.getStdNew());
		}
		if (rule.getStdOld() != null) {
			map.put("stdOld", rule.getStdOld());
		}
		if (rule.getFoodCap() != null) {
			map.put("foodCap", rule.getFoodCap());
		}
		if (rule.getFoodNew() != null) {
			map.put("foodNew", rule.getFoodNew());
		}
		return map;
	}

	private Long userId(String username) {
		return users.requireByUsername(username).getId();
	}

	private String text(JsonNode node, String field) {
		if (node == null || node.isMissingNode() || !node.has(field) || node.get(field).isNull()) {
			return null;
		}
		String value = node.get(field).asText();
		return value == null || value.isBlank() ? null : value;
	}

	private String or(String value, String fallback) {
		return value == null || value.isBlank() ? fallback : value;
	}

	private String nvl(String value) {
		return value == null ? "" : value;
	}

	private BigDecimal decimal(JsonNode node, String field) {
		if (node == null || !node.has(field) || node.get(field).isNull()) {
			return BigDecimal.ZERO;
		}
		try {
			return node.get(field).decimalValue();
		}
		catch (Exception ex) {
			return BigDecimal.ZERO;
		}
	}

	private BigDecimal decimalOrNull(JsonNode node, String field) {
		if (node == null || !node.has(field) || node.get(field).isNull() || !node.get(field).isNumber()) {
			return null;
		}
		return node.get(field).decimalValue();
	}

	private LocalDate date(String value) {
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

	private String dateText(LocalDate date) {
		return date == null ? "" : date.toString();
	}

	private String jsonText(JsonNode node) {
		if (node == null || node.isNull() || node.isMissingNode()) {
			return null;
		}
		return node.toString();
	}

	private Object readJson(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return mapper.readValue(value, Object.class);
		}
		catch (Exception ex) {
			return null;
		}
	}
}
