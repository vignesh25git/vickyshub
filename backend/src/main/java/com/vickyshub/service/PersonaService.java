package com.vickyshub.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.entity.PersonaBudget;
import com.vickyshub.entity.PersonaCcPayment;
import com.vickyshub.entity.PersonaCcStatementReview;
import com.vickyshub.entity.PersonaCreditCard;
import com.vickyshub.entity.PersonaDocument;
import com.vickyshub.entity.PersonaDue;
import com.vickyshub.entity.PersonaExpense;
import com.vickyshub.entity.PersonaExpenseCategory;
import com.vickyshub.entity.PersonaExpenseSubcategory;
import com.vickyshub.entity.PersonaPaymentMode;
import com.vickyshub.entity.PersonaPurchase;
import com.vickyshub.entity.PersonaReminder;
import com.vickyshub.entity.PersonaRentPayment;
import com.vickyshub.entity.PersonaRental;
import com.vickyshub.entity.PersonaSetting;
import com.vickyshub.entity.PersonaSubscription;
import com.vickyshub.entity.PersonaSubscriptionFamily;
import com.vickyshub.entity.PersonaSubscriptionRenewal;
import com.vickyshub.entity.PersonaTaxFamily;
import com.vickyshub.entity.PersonaTaxPayment;
import com.vickyshub.entity.PersonaTodo;
import com.vickyshub.entity.PersonaUtilityBill;
import com.vickyshub.entity.PersonaUtilityFamily;
import com.vickyshub.repository.PersonaBudgetRepository;
import com.vickyshub.repository.PersonaCcPaymentRepository;
import com.vickyshub.repository.PersonaCcStatementReviewRepository;
import com.vickyshub.repository.PersonaCreditCardRepository;
import com.vickyshub.repository.PersonaDocumentRepository;
import com.vickyshub.repository.PersonaDueRepository;
import com.vickyshub.repository.PersonaExpenseCategoryRepository;
import com.vickyshub.repository.PersonaExpenseRepository;
import com.vickyshub.repository.PersonaExpenseSubcategoryRepository;
import com.vickyshub.repository.PersonaPaymentModeRepository;
import com.vickyshub.repository.PersonaPurchaseRepository;
import com.vickyshub.repository.PersonaReminderRepository;
import com.vickyshub.repository.PersonaRentPaymentRepository;
import com.vickyshub.repository.PersonaRentalRepository;
import com.vickyshub.repository.PersonaSettingRepository;
import com.vickyshub.repository.PersonaSubscriptionFamilyRepository;
import com.vickyshub.repository.PersonaSubscriptionRenewalRepository;
import com.vickyshub.repository.PersonaSubscriptionRepository;
import com.vickyshub.repository.PersonaTaxFamilyRepository;
import com.vickyshub.repository.PersonaTaxPaymentRepository;
import com.vickyshub.repository.PersonaTodoRepository;
import com.vickyshub.repository.PersonaUtilityBillRepository;
import com.vickyshub.repository.PersonaUtilityFamilyRepository;

import jakarta.persistence.EntityManager;
import tools.jackson.databind.JsonNode;

@Service
public class PersonaService {

	private static final List<String> DEFAULT_CATEGORIES = List.of(
			"Food", "Travel", "Groceries", "Bills", "Tax", "Health", "Education", "Shopping", "Fuel", "Entertainment", "Other");
	private static final List<String> DEFAULT_MODES = List.of("Cash", "Card 1", "Card 2", "Amazon Pay");

	private final UserService users;
	private final EntityManager entityManager;
	private final PersonaSettingRepository settings;
	private final PersonaExpenseCategoryRepository categories;
	private final PersonaExpenseSubcategoryRepository subcategories;
	private final PersonaPaymentModeRepository paymentModes;
	private final PersonaDueRepository dues;
	private final PersonaTaxFamilyRepository taxFamilies;
	private final PersonaTaxPaymentRepository taxes;
	private final PersonaUtilityFamilyRepository utilityFamilies;
	private final PersonaUtilityBillRepository utilities;
	private final PersonaSubscriptionFamilyRepository subscriptionFamilies;
	private final PersonaSubscriptionRepository subscriptions;
	private final PersonaSubscriptionRenewalRepository subscriptionRenewals;
	private final PersonaExpenseRepository expenses;
	private final PersonaPurchaseRepository purchases;
	private final PersonaDocumentRepository documents;
	private final PersonaRentalRepository rentals;
	private final PersonaRentPaymentRepository rentPayments;
	private final PersonaCreditCardRepository cards;
	private final PersonaCcPaymentRepository ccPayments;
	private final PersonaCcStatementReviewRepository ccReviews;
	private final PersonaBudgetRepository budgets;
	private final PersonaReminderRepository reminders;
	private final PersonaTodoRepository todos;

	public PersonaService(
			UserService users,
			EntityManager entityManager,
			PersonaSettingRepository settings,
			PersonaExpenseCategoryRepository categories,
			PersonaExpenseSubcategoryRepository subcategories,
			PersonaPaymentModeRepository paymentModes,
			PersonaDueRepository dues,
			PersonaTaxFamilyRepository taxFamilies,
			PersonaTaxPaymentRepository taxes,
			PersonaUtilityFamilyRepository utilityFamilies,
			PersonaUtilityBillRepository utilities,
			PersonaSubscriptionFamilyRepository subscriptionFamilies,
			PersonaSubscriptionRepository subscriptions,
			PersonaSubscriptionRenewalRepository subscriptionRenewals,
			PersonaExpenseRepository expenses,
			PersonaPurchaseRepository purchases,
			PersonaDocumentRepository documents,
			PersonaRentalRepository rentals,
			PersonaRentPaymentRepository rentPayments,
			PersonaCreditCardRepository cards,
			PersonaCcPaymentRepository ccPayments,
			PersonaCcStatementReviewRepository ccReviews,
			PersonaBudgetRepository budgets,
			PersonaReminderRepository reminders,
			PersonaTodoRepository todos) {
		this.users = users;
		this.entityManager = entityManager;
		this.settings = settings;
		this.categories = categories;
		this.subcategories = subcategories;
		this.paymentModes = paymentModes;
		this.dues = dues;
		this.taxFamilies = taxFamilies;
		this.taxes = taxes;
		this.utilityFamilies = utilityFamilies;
		this.utilities = utilities;
		this.subscriptionFamilies = subscriptionFamilies;
		this.subscriptions = subscriptions;
		this.subscriptionRenewals = subscriptionRenewals;
		this.expenses = expenses;
		this.purchases = purchases;
		this.documents = documents;
		this.rentals = rentals;
		this.rentPayments = rentPayments;
		this.cards = cards;
		this.ccPayments = ccPayments;
		this.ccReviews = ccReviews;
		this.budgets = budgets;
		this.reminders = reminders;
		this.todos = todos;
	}

	public boolean hasRows(Long userId) {
		return dues.countByUserId(userId) > 0
				|| taxes.countByUserId(userId) > 0
				|| utilities.countByUserId(userId) > 0
				|| subscriptions.countByUserId(userId) > 0
				|| expenses.countByUserId(userId) > 0
				|| purchases.countByUserId(userId) > 0
				|| rentals.countByUserId(userId) > 0
				|| cards.countByUserId(userId) > 0
				|| documents.countByUserId(userId) > 0
				|| budgets.countByUserId(userId) > 0
				|| reminders.countByUserId(userId) > 0
				|| todos.countByUserId(userId) > 0
				|| categories.countByUserId(userId) > 0;
	}

	public Map<String, Object> document(String username) {
		return documentFor(userId(username));
	}

	public Map<String, Object> dashboard(String username) {
		Map<String, Object> doc = document(username);
		List<Map<String, Object>> events = upcomingEvents(doc);
		List<Map<String, Object>> overdue = events.stream().filter(e -> {
			Integer days = PersonaCalc.daysUntil(String.valueOf(e.get("date")));
			return days != null && days < 0 && !Boolean.TRUE.equals(e.get("renewed"));
		}).toList();
		List<Map<String, Object>> soon = events.stream().filter(e -> {
			Integer days = PersonaCalc.daysUntil(String.valueOf(e.get("date")));
			return days != null && days <= 7 && !Boolean.TRUE.equals(e.get("renewed"));
		}).toList();
		List<Map<String, Object>> attention = events.stream().filter(e -> {
			Integer days = PersonaCalc.daysUntil(String.valueOf(e.get("date")));
			return days != null && days <= 2 && !Boolean.TRUE.equals(e.get("renewed"));
		}).toList();
		String month = PersonaCalc.currentMonth();
		List<Map<String, Object>> monthExpenses = list(doc, "expenses").stream()
				.filter(e -> month.equals(String.valueOf(e.getOrDefault("date", "")).substring(0, Math.min(7, String.valueOf(e.getOrDefault("date", "")).length()))))
				.toList();
		BigDecimal monthSpend = monthExpenses.stream().map(e -> PersonaCalc.money(e.get("amount"))).reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal iOwe = list(doc, "dues").stream()
				.filter(d -> !"paid".equals(d.get("status")) && !"owed_to_me".equals(d.get("direction")))
				.map(d -> PersonaCalc.money(d.get("amount")))
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal owedMe = list(doc, "dues").stream()
				.filter(d -> !"paid".equals(d.get("status")) && "owed_to_me".equals(d.get("direction")))
				.map(d -> PersonaCalc.money(d.get("amount")))
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		List<Map<String, Object>> activeSubs = list(doc, "subscriptions").stream().filter(this::currentSub).toList();
		double subMonthly = activeSubs.stream()
				.mapToDouble(s -> PersonaCalc.monthlySubAmount(String.valueOf(s.get("cycle")), PersonaCalc.money(s.get("amount"))))
				.sum();
		Map<String, Object> badges = new LinkedHashMap<>();
		badges.put("dues", list(doc, "dues").stream().filter(d -> !"paid".equals(d.get("status"))).count());
		badges.put("tax", list(doc, "taxes").stream().anyMatch(t -> Boolean.TRUE.equals(t.get("current")) && within(t.get("nextDue"), 14)));
		badges.put("subs", activeSubs.stream().filter(s -> within(s.get("nextDue"), 7)).count());
		badges.put("subsHot", activeSubs.stream().anyMatch(s -> overdueDate(s.get("nextDue"))));
		List<Map<String, Object>> activeUtils = list(doc, "utilities").stream().filter(this::currentUtil).toList();
		badges.put("utilities", activeUtils.stream().filter(u -> within(u.get("nextDue"), 7)).count());
		badges.put("utilitiesHot", activeUtils.stream().anyMatch(u -> overdueDate(u.get("nextDue"))));
		badges.put("reminders", list(doc, "reminders").stream().anyMatch(r -> !Boolean.TRUE.equals(r.get("done")) && dueOrOverdue(r.get("dueDate"))));
		badges.put("todos", list(doc, "todos").stream().filter(t -> !Boolean.TRUE.equals(t.get("done"))).count());
		badges.put("rentals", list(doc, "rentals").stream().anyMatch(r -> {
			Integer days = PersonaCalc.daysUntil(String.valueOf(r.getOrDefault("agreementEnd", "")));
			return days != null && days <= 30;
		}));
		badges.put("cards", list(doc, "creditCards").stream().filter(c -> {
			Map<String, Object> cycle = map(c.get("openCycle"));
			return cycle != null && !Boolean.TRUE.equals(c.get("cyclePaid")) && within(cycle.get("dueDate"), 7);
		}).count());
		badges.put("cardsHot", list(doc, "creditCards").stream().anyMatch(c -> {
			Map<String, Object> cycle = map(c.get("openCycle"));
			return cycle != null && !Boolean.TRUE.equals(c.get("cyclePaid")) && overdueDate(cycle.get("dueDate"));
		}));
		Map<String, Object> budget = budget(username, month);
		badges.put("budget", Boolean.TRUE.equals(budget.get("over")));

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("overdueCount", overdue.size());
		out.put("soonCount", soon.size());
		out.put("iOwe", iOwe);
		out.put("owedMe", owedMe);
		out.put("monthSpend", monthSpend);
		out.put("monthExpenseCount", monthExpenses.size());
		out.put("subMonthly", Math.round(subMonthly));
		out.put("activeSubCount", activeSubs.size());
		out.put("attention", attention.stream().limit(6).toList());
		out.put("upcoming", events);
		out.put("badges", badges);
		out.put("empty", isEmpty(doc));
		return out;
	}

	public Map<String, Object> budget(String username, String month) {
		Map<String, Object> doc = document(username);
		String ym = month == null || month.isBlank() ? PersonaCalc.currentMonth() : month;
		Set<String> cats = new LinkedHashSet<>();
		settingsMap(doc).get("categories");
		Object catObj = settingsMap(doc).get("categories");
		if (catObj instanceof List<?> list) {
			list.forEach(item -> cats.add(String.valueOf(item)));
		}
		list(doc, "expenses").stream()
				.filter(e -> ym.equals(monthOf(e.get("date"))))
				.forEach(e -> cats.add(String.valueOf(e.getOrDefault("category", "Other"))));
		list(doc, "budgets").stream()
				.filter(b -> ym.equals(b.get("month")))
				.forEach(b -> cats.add(String.valueOf(b.get("category"))));
		List<Map<String, Object>> rows = new ArrayList<>();
		BigDecimal plannedTotal = BigDecimal.ZERO;
		BigDecimal actualTotal = BigDecimal.ZERO;
		int overCount = 0;
		for (String cat : cats.stream().sorted().toList()) {
			BigDecimal planned = list(doc, "budgets").stream()
					.filter(b -> ym.equals(b.get("month")) && cat.equals(b.get("category")))
					.map(b -> PersonaCalc.money(b.get("planned")))
					.findFirst()
					.orElse(BigDecimal.ZERO);
			BigDecimal actual = list(doc, "expenses").stream()
					.filter(e -> ym.equals(monthOf(e.get("date"))) && cat.equals(String.valueOf(e.getOrDefault("category", "Other"))))
					.map(e -> PersonaCalc.money(e.get("amount")))
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			plannedTotal = plannedTotal.add(planned);
			actualTotal = actualTotal.add(actual);
			boolean over = planned.compareTo(BigDecimal.ZERO) > 0 && actual.compareTo(planned) > 0;
			if (over) {
				overCount += 1;
			}
			Map<String, Object> row = new LinkedHashMap<>();
			row.put("category", cat);
			row.put("planned", planned);
			row.put("actual", actual);
			row.put("variance", actual.subtract(planned));
			row.put("usedPct", planned.compareTo(BigDecimal.ZERO) > 0
					? actual.multiply(BigDecimal.valueOf(100)).divide(planned, 0, java.math.RoundingMode.HALF_UP)
					: 0);
			row.put("over", over);
			rows.add(row);
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("month", ym);
		out.put("plannedTotal", plannedTotal);
		out.put("actualTotal", actualTotal);
		out.put("overCount", overCount);
		out.put("over", overCount > 0);
		out.put("rows", rows);
		return out;
	}

	public Map<String, Object> graphs(String username, String month) {
		Map<String, Object> doc = document(username);
		String ym = month == null || month.isBlank() ? PersonaCalc.currentMonth() : month;
		List<Map<String, Object>> monthList = list(doc, "expenses").stream()
				.filter(e -> ym.equals(monthOf(e.get("date"))))
				.toList();
		BigDecimal monthTotal = monthList.stream().map(e -> PersonaCalc.money(e.get("amount"))).reduce(BigDecimal.ZERO, BigDecimal::add);
		List<Map<String, Object>> monthly = new ArrayList<>();
		YearMonth cursor = YearMonth.parse(PersonaCalc.currentMonth()).minusMonths(11);
		BigDecimal yearTotal = BigDecimal.ZERO;
		for (int i = 0; i < 12; i++) {
			String key = cursor.plusMonths(i).toString();
			BigDecimal value = list(doc, "expenses").stream()
					.filter(e -> key.equals(monthOf(e.get("date"))))
					.map(e -> PersonaCalc.money(e.get("amount")))
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			yearTotal = yearTotal.add(value);
			Map<String, Object> point = new LinkedHashMap<>();
			point.put("month", key);
			point.put("value", value);
			point.put("selected", key.equals(ym));
			monthly.add(point);
		}
		Map<String, BigDecimal> byCat = new LinkedHashMap<>();
		monthList.forEach(e -> {
			String cat = String.valueOf(e.getOrDefault("category", "Other"));
			byCat.put(cat, byCat.getOrDefault(cat, BigDecimal.ZERO).add(PersonaCalc.money(e.get("amount"))));
		});
		List<Map<String, Object>> categoriesOut = byCat.entrySet().stream()
				.sorted((a, b) -> b.getValue().compareTo(a.getValue()))
				.map(entry -> Map.<String, Object>of("label", entry.getKey(), "value", entry.getValue()))
				.toList();
		int days = YearMonth.parse(ym).lengthOfMonth();
		List<Map<String, Object>> daily = new ArrayList<>();
		BigDecimal peak = BigDecimal.ZERO;
		int peakDay = 0;
		for (int day = 1; day <= days; day++) {
			String suffix = String.format("%02d", day);
			BigDecimal value = monthList.stream()
					.filter(e -> {
						String date = String.valueOf(e.getOrDefault("date", ""));
						return date.length() >= 10 && date.substring(8, 10).equals(suffix);
					})
					.map(e -> PersonaCalc.money(e.get("amount")))
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			if (value.compareTo(peak) > 0) {
				peak = value;
				peakDay = day;
			}
			daily.add(Map.of("day", day, "value", value));
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("month", ym);
		out.put("monthTotal", monthTotal);
		out.put("monthCount", monthList.size());
		out.put("yearTotal", yearTotal);
		out.put("monthly", monthly);
		out.put("categories", categoriesOut);
		out.put("daily", daily);
		out.put("peakDay", peakDay);
		out.put("peakValue", peak);
		return out;
	}

	public List<Map<String, Object>> collection(String username, String key) {
		return list(document(username), key);
	}

	public Map<String, Object> settingsView(String username) {
		return settingsMap(document(username));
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
			seedDefaults(userId, null);
			return;
		}
		JsonNode settingsNode = root.path("settings");
		seedDefaults(userId, settingsNode);
		saveDues(userId, root.path("dues"));
		saveTaxes(userId, root.path("taxes"));
		saveUtilities(userId, root.path("utilities"));
		saveSubscriptions(userId, root.path("subscriptions"), root.path("subRenewalLog"));
		saveExpenses(userId, root.path("expenses"));
		savePurchases(userId, root.path("purchases"));
		saveDocuments(userId, root.path("documents"));
		saveRentals(userId, root.path("rentals"), root.path("rentPayments"));
		saveCards(userId, root.path("creditCards"), root.path("ccPayments"), root.path("ccStmtReviews"));
		saveBudgets(userId, root.path("budgets"));
		saveReminders(userId, root.path("reminders"));
		saveTodos(userId, root.path("todos"));
	}

	private Map<String, Object> documentFor(Long userId) {
		Map<Long, String> taxFamilyCodes = new LinkedHashMap<>();
		taxFamilies.findByUserIdOrderByIdAsc(userId).forEach(row -> taxFamilyCodes.put(row.getId(), row.getCode()));
		Map<Long, String> utilFamilyCodes = new LinkedHashMap<>();
		utilityFamilies.findByUserIdOrderByIdAsc(userId).forEach(row -> utilFamilyCodes.put(row.getId(), row.getCode()));
		Map<Long, String> subFamilyCodes = new LinkedHashMap<>();
		subscriptionFamilies.findByUserIdOrderByIdAsc(userId).forEach(row -> subFamilyCodes.put(row.getId(), row.getCode()));
		Map<Long, String> rentalCodes = new LinkedHashMap<>();
		rentals.findByUserIdOrderByIdDesc(userId).forEach(row -> rentalCodes.put(row.getId(), row.getCode()));
		Map<Long, String> cardCodes = new LinkedHashMap<>();
		cards.findByUserIdOrderByIdDesc(userId).forEach(row -> cardCodes.put(row.getId(), row.getCode()));

		List<Map<String, Object>> taxRows = taxes.findByUserIdOrderByIdDesc(userId).stream().map(row -> taxMap(row, taxFamilyCodes)).toList();
		List<Map<String, Object>> utilRows = utilities.findByUserIdOrderByIdDesc(userId).stream().map(row -> utilMap(row, utilFamilyCodes)).toList();
		List<Map<String, Object>> subRows = subscriptions.findByUserIdOrderByIdDesc(userId).stream().map(row -> subMap(row, subFamilyCodes)).toList();
		List<Map<String, Object>> cardRows = cards.findByUserIdOrderByIdDesc(userId).stream().map(this::cardMap).toList();
		List<Map<String, Object>> ccPayRows = ccPayments.findByUserIdOrderByIdDesc(userId).stream().map(row -> ccPayMap(row, cardCodes)).toList();
		for (Map<String, Object> card : cardRows) {
			List<String> paid = ccPayRows.stream()
					.filter(p -> String.valueOf(card.get("id")).equals(String.valueOf(p.get("cardId"))))
					.map(p -> String.valueOf(p.get("periodKey")))
					.toList();
			Map<String, Object> cycle = PersonaCalc.openCycle(
					String.valueOf(card.get("id")),
					((Number) card.get("statementDay")).intValue(),
					((Number) card.get("gracePeriodDays")).intValue(),
					((Number) card.get("billingStartDay")).intValue(),
					((Number) card.get("billingEndDay")).intValue(),
					paid);
			card.put("openCycle", cycle);
			card.put("cyclePaid", paid.contains(String.valueOf(cycle.get("periodKey"))));
		}
		for (Map<String, Object> tax : taxRows) {
			List<Map<String, Object>> family = taxRows.stream()
					.filter(other -> String.valueOf(tax.get("familyId")).equals(String.valueOf(other.get("familyId"))))
					.toList();
			tax.put("current", PersonaCalc.currentTax(tax, family));
		}
		for (Map<String, Object> util : utilRows) {
			List<Map<String, Object>> family = utilRows.stream()
					.filter(other -> String.valueOf(util.get("familyId")).equals(String.valueOf(other.get("familyId"))))
					.toList();
			util.put("role", PersonaCalc.utilRole(util, family));
		}

		Map<String, Object> doc = new LinkedHashMap<>();
		doc.put("dues", dues.findByUserIdOrderByIdDesc(userId).stream().map(this::dueMap).toList());
		doc.put("taxes", taxRows);
		doc.put("utilities", utilRows);
		doc.put("subscriptions", subRows);
		doc.put("expenses", expenses.findByUserIdOrderByExpenseDateDescIdDesc(userId).stream().map(this::expenseMap).toList());
		doc.put("purchases", purchases.findByUserIdOrderByIdDesc(userId).stream().map(this::purchaseMap).toList());
		doc.put("rentals", rentals.findByUserIdOrderByIdDesc(userId).stream().map(this::rentalMap).toList());
		doc.put("rentPayments", rentPayments.findByUserIdOrderByIdDesc(userId).stream().map(row -> rentPayMap(row, rentalCodes)).toList());
		doc.put("subRenewalLog", subscriptionRenewals.findByUserIdOrderByIdDesc(userId).stream().map(row -> renewalMap(row, subFamilyCodes)).toList());
		doc.put("creditCards", cardRows);
		doc.put("ccPayments", ccPayRows);
		doc.put("ccStmtReviews", ccReviews.findByUserIdOrderByIdDesc(userId).stream().map(row -> reviewMap(row, cardCodes)).toList());
		doc.put("documents", documents.findByUserIdOrderByIdDesc(userId).stream().map(this::documentMap).toList());
		doc.put("budgets", budgets.findByUserIdOrderByIdDesc(userId).stream().map(this::budgetMap).toList());
		doc.put("reminders", reminders.findByUserIdOrderByIdDesc(userId).stream().map(this::reminderMap).toList());
		doc.put("todos", todos.findByUserIdOrderByIdDesc(userId).stream().map(this::todoMap).toList());
		doc.put("settings", settingsMapFor(userId));
		return doc;
	}

	private void clear(Long userId) {
		ccReviews.deleteByUserId(userId);
		ccPayments.deleteByUserId(userId);
		rentPayments.deleteByUserId(userId);
		subscriptionRenewals.deleteByUserId(userId);
		taxes.deleteByUserId(userId);
		utilities.deleteByUserId(userId);
		subscriptions.deleteByUserId(userId);
		cards.deleteByUserId(userId);
		rentals.deleteByUserId(userId);
		taxFamilies.deleteByUserId(userId);
		utilityFamilies.deleteByUserId(userId);
		subscriptionFamilies.deleteByUserId(userId);
		subcategories.deleteByUserId(userId);
		categories.deleteByUserId(userId);
		paymentModes.deleteByUserId(userId);
		dues.deleteByUserId(userId);
		expenses.deleteByUserId(userId);
		purchases.deleteByUserId(userId);
		documents.deleteByUserId(userId);
		budgets.deleteByUserId(userId);
		reminders.deleteByUserId(userId);
		todos.deleteByUserId(userId);
		settings.deleteByUserId(userId);
		entityManager.flush();
	}

	private void seedDefaults(Long userId, JsonNode settingsNode) {
		PersonaSetting setting = new PersonaSetting();
		setting.setUserId(userId);
		setting.setDarkMode(settingsNode != null && settingsNode.path("darkMode").asBoolean(false));
		setting.setAutoExport(settingsNode == null || settingsNode.path("autoExport").asBoolean(true));
		setting.setLastAutoExport(instant(text(settingsNode, "lastAutoExport")));
		String currency = text(settingsNode, "currency");
		setting.setCurrency(currency == null ? "INR" : currency);
		settings.save(setting);

		List<String> cats = stringList(settingsNode == null ? null : settingsNode.path("categories"));
		if (cats.isEmpty()) {
			cats = new ArrayList<>(DEFAULT_CATEGORIES);
		}
		Map<String, Long> catIds = new LinkedHashMap<>();
		int order = 0;
		for (String name : cats) {
			PersonaExpenseCategory row = new PersonaExpenseCategory();
			row.setUserId(userId);
			row.setName(name);
			row.setSortOrder(order++);
			categories.save(row);
			catIds.put(name, row.getId());
		}
		JsonNode subs = settingsNode == null ? null : settingsNode.path("subcategories");
		if (subs != null && subs.isObject()) {
			subs.properties().forEach(entry -> {
				Long categoryId = catIds.get(entry.getKey());
				if (categoryId == null) {
					return;
				}
				int subOrder = 0;
				for (JsonNode item : entry.getValue()) {
					String name = item.asText("");
					if (name.isBlank()) {
						continue;
					}
					PersonaExpenseSubcategory row = new PersonaExpenseSubcategory();
					row.setUserId(userId);
					row.setCategoryId(categoryId);
					row.setName(name);
					row.setSortOrder(subOrder++);
					subcategories.save(row);
				}
			});
		}
		List<String> modes = stringList(settingsNode == null ? null : settingsNode.path("paymentModes"));
		if (modes.isEmpty()) {
			modes = new ArrayList<>(DEFAULT_MODES);
		}
		int modeOrder = 0;
		for (String name : modes) {
			PersonaPaymentMode row = new PersonaPaymentMode();
			row.setUserId(userId);
			row.setName(name);
			row.setSortOrder(modeOrder++);
			paymentModes.save(row);
		}
	}

	private void saveDues(Long userId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		for (JsonNode node : list) {
			PersonaDue row = new PersonaDue();
			row.setUserId(userId);
			row.setCode(code(node));
			row.setTitle(or(text(node, "title"), "Due"));
			row.setPerson(text(node, "person"));
			row.setAmount(decimal(node, "amount"));
			row.setDirection(or(text(node, "direction"), "i_owe"));
			row.setDueDate(date(text(node, "dueDate")));
			row.setStatus(or(text(node, "status"), "open"));
			row.setPaidOn(date(text(node, "paidOn")));
			row.setNotes(text(node, "notes"));
			dues.save(row);
		}
	}

	private void saveTaxes(Long userId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		Map<String, Long> familyIds = new LinkedHashMap<>();
		for (JsonNode node : list) {
			String familyCode = or(text(node, "familyId"), code(node));
			if (familyIds.containsKey(familyCode)) {
				continue;
			}
			PersonaTaxFamily family = new PersonaTaxFamily();
			family.setUserId(userId);
			family.setCode(familyCode);
			family.setTaxType(or(text(node, "type"), "Other"));
			family.setAccount(or(text(node, "account"), ""));
			taxFamilies.save(family);
			familyIds.put(familyCode, family.getId());
		}
		for (JsonNode node : list) {
			String type = or(text(node, "type"), "Other");
			Integer fyStart = node.path("fyStart").isMissingNode() || node.path("fyStart").isNull()
					? PersonaCalc.indianFyStartYear(date(text(node, "paidOn")))
					: node.path("fyStart").asInt();
			String half = PersonaCalc.halfYearTax(type) ? or(text(node, "half"), "") : "";
			PersonaTaxPayment row = new PersonaTaxPayment();
			row.setUserId(userId);
			row.setCode(code(node));
			row.setFamilyId(familyIds.get(or(text(node, "familyId"), row.getCode())));
			row.setTitle(text(node, "title"));
			row.setTaxType(type);
			row.setAccount(text(node, "account"));
			row.setFyStart(fyStart);
			row.setHalf(half);
			String period = text(node, "period");
			row.setPeriodLabel(period == null ? PersonaCalc.taxPeriodLabel(fyStart, half, type) : period);
			row.setAmount(decimal(node, "amount"));
			row.setPaidOn(date(text(node, "paidOn")));
			row.setNextDue(date(text(node, "nextDue")));
			row.setNotes(text(node, "notes"));
			taxes.save(row);
		}
	}

	private void saveUtilities(Long userId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		Map<String, Long> familyIds = new LinkedHashMap<>();
		for (JsonNode node : list) {
			String familyCode = or(text(node, "familyId"), code(node));
			if (familyIds.containsKey(familyCode)) {
				continue;
			}
			PersonaUtilityFamily family = new PersonaUtilityFamily();
			family.setUserId(userId);
			family.setCode(familyCode);
			family.setName(or(text(node, "name"), "Utility bill"));
			family.setUtilityType(text(node, "type"));
			family.setAccount(text(node, "account"));
			utilityFamilies.save(family);
			familyIds.put(familyCode, family.getId());
		}
		for (JsonNode node : list) {
			String cycle = or(text(node, "cycle"), "prepaid");
			int days = node.path("validityDays").asInt(0);
			if (days <= 0 && "prepaid30".equals(cycle)) {
				days = 30;
			}
			LocalDate start = date(or(text(node, "startDate"), text(node, "lastPaid")));
			LocalDate next = date(text(node, "nextDue"));
			if (next == null) {
				next = PersonaCalc.nextFromCycle(start, cycle, days);
			}
			PersonaUtilityBill row = new PersonaUtilityBill();
			row.setUserId(userId);
			row.setCode(code(node));
			row.setFamilyId(familyIds.get(or(text(node, "familyId"), row.getCode())));
			row.setName(or(text(node, "name"), "Utility bill"));
			row.setUtilityType(text(node, "type"));
			row.setAccount(text(node, "account"));
			row.setAmount(decimal(node, "amount"));
			row.setCycle(cycle);
			row.setValidityDays(days);
			row.setStartDate(start);
			row.setLastPaid(date(or(text(node, "lastPaid"), text(node, "startDate"))));
			row.setNextDue(next);
			row.setStatus(or(text(node, "status"), "active"));
			row.setNotes(text(node, "notes"));
			utilities.save(row);
		}
	}

	private void saveSubscriptions(Long userId, JsonNode list, JsonNode renewals) {
		if (!list.isArray()) {
			return;
		}
		Map<String, Long> familyIds = new LinkedHashMap<>();
		for (JsonNode node : list) {
			String familyCode = or(text(node, "familyId"), code(node));
			if (familyIds.containsKey(familyCode)) {
				continue;
			}
			PersonaSubscriptionFamily family = new PersonaSubscriptionFamily();
			family.setUserId(userId);
			family.setCode(familyCode);
			family.setName(or(text(node, "name"), "Subscription"));
			family.setCategory(or(text(node, "category"), "Entertainment"));
			subscriptionFamilies.save(family);
			familyIds.put(familyCode, family.getId());
		}
		if (renewals.isArray()) {
			for (JsonNode node : renewals) {
				String familyCode = or(text(node, "familyId"), text(node, "subId"));
				if (familyCode != null && !familyIds.containsKey(familyCode)) {
					PersonaSubscriptionFamily family = new PersonaSubscriptionFamily();
					family.setUserId(userId);
					family.setCode(familyCode);
					family.setName("Subscription");
					family.setCategory("Entertainment");
					subscriptionFamilies.save(family);
					familyIds.put(familyCode, family.getId());
				}
			}
		}
		for (JsonNode node : list) {
			String cycle = or(text(node, "cycle"), "monthly");
			LocalDate start = date(or(text(node, "startDate"), text(node, "lastPaid")));
			LocalDate next = date(text(node, "nextDue"));
			if (next == null) {
				next = PersonaCalc.nextFromCycle(start, cycle, 0);
			}
			PersonaSubscription row = new PersonaSubscription();
			row.setUserId(userId);
			row.setCode(code(node));
			row.setFamilyId(familyIds.get(or(text(node, "familyId"), row.getCode())));
			row.setName(or(text(node, "name"), "Subscription"));
			row.setAmount(decimal(node, "amount"));
			row.setCycle(cycle);
			row.setStartDate(start);
			row.setLastPaid(date(or(text(node, "lastPaid"), text(node, "startDate"))));
			row.setNextDue(PersonaCalc.oneTime(cycle) ? null : next);
			row.setCategory(or(text(node, "category"), "Entertainment"));
			row.setStatus(or(text(node, "status"), "active"));
			row.setNotes(text(node, "notes"));
			subscriptions.save(row);
		}
		if (renewals.isArray()) {
			for (JsonNode node : renewals) {
				String familyCode = or(text(node, "familyId"), text(node, "subId"));
				Long familyId = familyCode == null ? null : familyIds.get(familyCode);
				if (familyId == null) {
					continue;
				}
				PersonaSubscriptionRenewal row = new PersonaSubscriptionRenewal();
				row.setUserId(userId);
				row.setCode(code(node));
				row.setFamilyId(familyId);
				row.setSubscriptionCode(text(node, "subId"));
				row.setAmount(decimal(node, "amount"));
				row.setCycle(text(node, "cycle"));
				row.setStartDate(date(text(node, "startDate")));
				row.setLastPaid(date(text(node, "lastPaid")));
				row.setNextDue(date(text(node, "nextDue")));
				row.setLoggedOn(date(text(node, "loggedOn")));
				subscriptionRenewals.save(row);
			}
		}
	}

	private void saveExpenses(Long userId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		for (JsonNode node : list) {
			LocalDate day = date(text(node, "date"));
			if (day == null) {
				continue;
			}
			PersonaExpense row = new PersonaExpense();
			row.setUserId(userId);
			row.setCode(code(node));
			row.setTitle(or(text(node, "title"), "Expense"));
			row.setAmount(decimal(node, "amount"));
			row.setExpenseDate(day);
			row.setCategory(or(text(node, "category"), "Other"));
			row.setSubcategory(text(node, "subcategory"));
			row.setPaymentMode(text(node, "paymentMode"));
			row.setNotes(text(node, "notes"));
			row.setSourceId(text(node, "sourceId"));
			expenses.save(row);
		}
	}

	private void savePurchases(Long userId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		for (JsonNode node : list) {
			LocalDate day = date(text(node, "date"));
			BigDecimal years = node.path("warrantyYears").isMissingNode() || node.path("warrantyYears").isNull()
					? null
					: decimal(node, "warrantyYears");
			LocalDate until = date(text(node, "warrantyUntil"));
			if (until == null) {
				until = PersonaCalc.addYears(day, years);
			}
			PersonaPurchase row = new PersonaPurchase();
			row.setUserId(userId);
			row.setCode(code(node));
			row.setTitle(or(text(node, "title"), "Purchase"));
			row.setAmount(decimal(node, "amount"));
			row.setPurchaseDate(day);
			row.setVendor(text(node, "vendor"));
			row.setWarrantyYears(years);
			row.setWarrantyUntil(until);
			row.setReturnStatus(or(text(node, "returnStatus"), "kept"));
			row.setReturnDate(date(text(node, "returnDate")));
			row.setRefundAmount(decimal(node, "refundAmount"));
			row.setRefundDate(date(text(node, "refundDate")));
			row.setNotes(text(node, "notes"));
			purchases.save(row);
		}
	}

	private void saveDocuments(Long userId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		for (JsonNode node : list) {
			PersonaDocument row = new PersonaDocument();
			row.setUserId(userId);
			row.setCode(code(node));
			row.setDocType(or(text(node, "type"), "Other"));
			row.setName(or(text(node, "name"), row.getDocType()));
			row.setNumber(text(node, "number"));
			row.setProvider(text(node, "provider"));
			row.setAmount(decimal(node, "amount"));
			row.setIssueDate(date(text(node, "issueDate")));
			row.setExpiryDate(date(text(node, "expiryDate")));
			row.setNotes(text(node, "notes"));
			documents.save(row);
		}
	}

	private void saveRentals(Long userId, JsonNode list, JsonNode payments) {
		if (!list.isArray()) {
			return;
		}
		Map<String, Long> rentalIds = new LinkedHashMap<>();
		for (JsonNode node : list) {
			LocalDate start = date(text(node, "agreementStart"));
			Integer months = node.path("agreementMonths").isMissingNode() || node.path("agreementMonths").isNull()
					? null
					: node.path("agreementMonths").asInt();
			LocalDate end = date(text(node, "agreementEnd"));
			if (end == null && start != null && months != null && months > 0) {
				end = PersonaCalc.addMonths(start, months);
			}
			BigDecimal rent = node.hasNonNull("rentAmount") ? decimal(node, "rentAmount") : decimal(node, "amount");
			BigDecimal amount = node.hasNonNull("amount") ? decimal(node, "amount") : rent;
			PersonaRental row = new PersonaRental();
			row.setUserId(userId);
			row.setCode(code(node));
			row.setTitle(or(text(node, "title"), "Rental"));
			row.setTenant(text(node, "tenant"));
			row.setPhone(text(node, "phone"));
			row.setRentAmount(rent);
			row.setAmount(amount);
			row.setRentTiming(or(text(node, "rentTiming"), "upfront"));
			row.setDueDay(Math.min(31, Math.max(1, node.path("dueDay").asInt(1))));
			row.setAgreementStart(start);
			row.setAgreementMonths(months);
			row.setAgreementEnd(end);
			row.setStatus(or(text(node, "status"), "active"));
			row.setNotes(text(node, "notes"));
			rentals.save(row);
			rentalIds.put(row.getCode(), row.getId());
		}
		if (payments.isArray()) {
			for (JsonNode node : payments) {
				Long rentalId = rentalIds.get(text(node, "rentalId"));
				if (rentalId == null) {
					continue;
				}
				PersonaRentPayment row = new PersonaRentPayment();
				row.setUserId(userId);
				row.setCode(code(node));
				row.setRentalId(rentalId);
				row.setMonthKey(or(text(node, "month"), PersonaCalc.currentMonth()));
				row.setAmount(decimal(node, "amount"));
				row.setPaidOn(date(text(node, "paidOn")));
				rentPayments.save(row);
			}
		}
	}

	private void saveCards(Long userId, JsonNode list, JsonNode payments, JsonNode reviews) {
		if (!list.isArray()) {
			return;
		}
		Map<String, Long> cardIds = new LinkedHashMap<>();
		for (JsonNode node : list) {
			PersonaCreditCard row = new PersonaCreditCard();
			row.setUserId(userId);
			row.setCode(code(node));
			row.setName(or(text(node, "name"), "Credit card"));
			row.setBillingStartDay(Math.min(31, Math.max(1, node.path("billingStartDay").asInt(1))));
			row.setBillingEndDay(Math.min(31, Math.max(1, node.path("billingEndDay").asInt(1))));
			row.setStatementDay(Math.min(31, Math.max(1, node.path("statementDay").asInt(18))));
			int grace = node.path("gracePeriodDays").asInt(18);
			row.setGracePeriodDays(grace > 0 ? grace : 18);
			row.setNotes(text(node, "notes"));
			cards.save(row);
			cardIds.put(row.getCode(), row.getId());
		}
		if (payments.isArray()) {
			for (JsonNode node : payments) {
				Long cardId = cardIds.get(text(node, "cardId"));
				if (cardId == null) {
					continue;
				}
				PersonaCcPayment row = new PersonaCcPayment();
				row.setUserId(userId);
				row.setCode(code(node));
				row.setCardId(cardId);
				row.setPeriodKey(or(text(node, "periodKey"), PersonaCalc.currentMonth()));
				row.setPaidOn(date(text(node, "paidOn")));
				row.setNoDue(node.path("noDue").asBoolean(false));
				ccPayments.save(row);
			}
		}
		if (reviews.isArray()) {
			for (JsonNode node : reviews) {
				Long cardId = cardIds.get(text(node, "cardId"));
				if (cardId == null) {
					continue;
				}
				PersonaCcStatementReview row = new PersonaCcStatementReview();
				row.setUserId(userId);
				row.setCardId(cardId);
				row.setPeriodKey(or(text(node, "periodKey"), PersonaCalc.currentMonth()));
				row.setReviewedOn(date(text(node, "reviewedOn")));
				ccReviews.save(row);
			}
		}
	}

	private void saveBudgets(Long userId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		for (JsonNode node : list) {
			PersonaBudget row = new PersonaBudget();
			row.setUserId(userId);
			row.setCode(code(node));
			row.setMonthKey(or(text(node, "month"), PersonaCalc.currentMonth()));
			row.setCategory(or(text(node, "category"), "Other"));
			row.setPlanned(decimal(node, "planned"));
			budgets.save(row);
		}
	}

	private void saveReminders(Long userId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		for (JsonNode node : list) {
			PersonaReminder row = new PersonaReminder();
			row.setUserId(userId);
			row.setCode(code(node));
			row.setTitle(or(text(node, "title"), "Reminder"));
			row.setDueDate(date(text(node, "dueDate")));
			row.setNotes(text(node, "notes"));
			row.setDone(node.path("done").asBoolean(false));
			reminders.save(row);
		}
	}

	private void saveTodos(Long userId, JsonNode list) {
		if (!list.isArray()) {
			return;
		}
		for (JsonNode node : list) {
			PersonaTodo row = new PersonaTodo();
			row.setUserId(userId);
			row.setCode(code(node));
			row.setTitle(or(text(node, "title"), "Todo"));
			row.setKind(or(text(node, "kind"), "todo"));
			row.setDueDate(date(text(node, "dueDate")));
			row.setAmount(decimal(node, "amount"));
			row.setNotes(text(node, "notes"));
			row.setDone(node.path("done").asBoolean(false));
			todos.save(row);
		}
	}

	private Map<String, Object> settingsMapFor(Long userId) {
		PersonaSetting setting = settings.findById(userId).orElse(null);
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("darkMode", setting != null && setting.isDarkMode());
		map.put("autoExport", setting == null || setting.isAutoExport());
		map.put("lastAutoExport", setting == null || setting.getLastAutoExport() == null ? null : setting.getLastAutoExport().toString());
		map.put("currency", setting == null ? "INR" : setting.getCurrency());
		List<PersonaExpenseCategory> cats = categories.findByUserIdOrderBySortOrderAscIdAsc(userId);
		map.put("categories", cats.stream().map(PersonaExpenseCategory::getName).toList());
		Map<String, List<String>> subs = new LinkedHashMap<>();
		Map<Long, String> catNames = new LinkedHashMap<>();
		cats.forEach(cat -> {
			catNames.put(cat.getId(), cat.getName());
			subs.put(cat.getName(), new ArrayList<>());
		});
		subcategories.findByUserIdOrderBySortOrderAscIdAsc(userId).forEach(sub -> {
			String cat = catNames.get(sub.getCategoryId());
			if (cat != null) {
				subs.get(cat).add(sub.getName());
			}
		});
		map.put("subcategories", subs);
		map.put("paymentModes", paymentModes.findByUserIdOrderBySortOrderAscIdAsc(userId).stream().map(PersonaPaymentMode::getName).toList());
		map.put("taxFamiliesFixedV2", true);
		return map;
	}

	private List<Map<String, Object>> upcomingEvents(Map<String, Object> doc) {
		List<Map<String, Object>> items = new ArrayList<>();
		list(doc, "dues").stream().filter(d -> !"paid".equals(d.get("status")) && notBlank(d.get("dueDate"))).forEach(d -> items.add(event(
				d.get("dueDate"), d.get("title"),
				("owed_to_me".equals(d.get("direction")) ? "Owed to you" : "You owe") + " · " + d.get("amount"),
				"Due", false)));
		list(doc, "taxes").stream().filter(t -> Boolean.TRUE.equals(t.get("current")) && notBlank(t.get("nextDue"))).forEach(t -> items.add(event(
				t.get("nextDue"), or(String.valueOf(t.getOrDefault("title", "")), String.valueOf(t.get("type"))),
				"Tax next due · last paid " + t.get("amount"), "Tax", false)));
		list(doc, "subscriptions").stream().filter(this::currentSub).filter(s -> notBlank(s.get("nextDue"))).forEach(s -> items.add(event(
				s.get("nextDue"), s.get("name"),
				"Subscription · " + s.get("amount") + " / " + s.getOrDefault("cycle", "monthly"), "Sub", false)));
		list(doc, "utilities").stream().filter(this::currentUtil).filter(u -> notBlank(u.get("nextDue"))).forEach(u -> {
			boolean renewed = list(doc, "utilities").stream().anyMatch(other ->
					String.valueOf(u.get("familyId")).equals(String.valueOf(other.get("familyId")))
							&& "upcoming".equals(other.get("role")));
			items.add(event(u.get("nextDue"), u.get("name"),
					u.getOrDefault("type", "Utility") + " · " + u.get("amount"), "Utility", renewed));
		});
		list(doc, "documents").stream().filter(d -> notBlank(d.get("expiryDate"))).forEach(d -> items.add(event(
				d.get("expiryDate"), or(String.valueOf(d.getOrDefault("name", "")), String.valueOf(d.get("type"))),
				String.valueOf(d.get("type")), "Document", false)));
		list(doc, "reminders").stream().filter(r -> !Boolean.TRUE.equals(r.get("done")) && notBlank(r.get("dueDate"))).forEach(r -> items.add(event(
				r.get("dueDate"), r.get("title"), or(String.valueOf(r.getOrDefault("notes", "")), "Reminder"), "Reminder", false)));
		list(doc, "todos").stream().filter(t -> !Boolean.TRUE.equals(t.get("done")) && notBlank(t.get("dueDate"))).forEach(t -> items.add(event(
				t.get("dueDate"), t.get("title"),
				"buy".equals(t.get("kind")) ? "Buy list" : or(String.valueOf(t.getOrDefault("notes", "")), "Todo"),
				"buy".equals(t.get("kind")) ? "Buy" : "Todo", false)));
		list(doc, "creditCards").forEach(c -> {
			if (Boolean.TRUE.equals(c.get("cyclePaid"))) {
				return;
			}
			Map<String, Object> cycle = map(c.get("openCycle"));
			if (cycle != null) {
				items.add(event(cycle.get("dueDate"), c.get("name"), "Credit card · statement " + cycle.get("statementDate"), "Card", false));
			}
		});
		items.sort((a, b) -> String.valueOf(a.get("date")).compareTo(String.valueOf(b.get("date"))));
		return items;
	}

	private Map<String, Object> event(Object date, Object title, Object sub, String kind, boolean renewed) {
		Map<String, Object> item = new LinkedHashMap<>();
		item.put("date", date == null ? "" : String.valueOf(date));
		item.put("title", title == null ? "" : String.valueOf(title));
		item.put("sub", sub == null ? "" : String.valueOf(sub));
		item.put("kind", kind);
		item.put("renewed", renewed);
		return item;
	}

	private boolean currentSub(Map<String, Object> sub) {
		String status = String.valueOf(sub.getOrDefault("status", ""));
		return !"paused".equals(status) && !"ended".equals(status) && !"stopped".equals(status);
	}

	private boolean currentUtil(Map<String, Object> util) {
		String status = String.valueOf(util.getOrDefault("status", ""));
		return !"paused".equals(status) && !"ended".equals(status) && !"stopped".equals(status) && !"superseded".equals(util.get("role"));
	}

	private boolean isEmpty(Map<String, Object> doc) {
		return List.of("dues", "taxes", "utilities", "subscriptions", "expenses", "purchases", "rentals", "creditCards", "documents", "budgets", "reminders", "todos")
				.stream()
				.allMatch(key -> list(doc, key).isEmpty());
	}

	@SuppressWarnings("unchecked")
	private List<Map<String, Object>> list(Map<String, Object> doc, String key) {
		Object value = doc.get(key);
		return value instanceof List<?> list ? (List<Map<String, Object>>) list : List.of();
	}

	@SuppressWarnings("unchecked")
	private Map<String, Object> settingsMap(Map<String, Object> doc) {
		Object value = doc.get("settings");
		return value instanceof Map<?, ?> map ? (Map<String, Object>) map : Map.of();
	}

	@SuppressWarnings("unchecked")
	private Map<String, Object> map(Object value) {
		return value instanceof Map<?, ?> map ? (Map<String, Object>) map : null;
	}

	private boolean within(Object date, int days) {
		Integer left = PersonaCalc.daysUntil(date == null ? null : String.valueOf(date));
		return left != null && left <= days;
	}

	private boolean overdueDate(Object date) {
		Integer left = PersonaCalc.daysUntil(date == null ? null : String.valueOf(date));
		return left != null && left < 0;
	}

	private boolean dueOrOverdue(Object date) {
		Integer left = PersonaCalc.daysUntil(date == null ? null : String.valueOf(date));
		return left != null && left <= 0;
	}

	private boolean notBlank(Object value) {
		return value != null && !String.valueOf(value).isBlank();
	}

	private String monthOf(Object date) {
		String text = date == null ? "" : String.valueOf(date);
		return text.length() >= 7 ? text.substring(0, 7) : "";
	}

	private Map<String, Object> dueMap(PersonaDue row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("title", row.getTitle());
		map.put("person", nvl(row.getPerson()));
		map.put("amount", row.getAmount());
		map.put("direction", row.getDirection());
		map.put("dueDate", PersonaCalc.dateText(row.getDueDate()));
		map.put("status", row.getStatus());
		map.put("paidOn", PersonaCalc.dateText(row.getPaidOn()));
		map.put("notes", nvl(row.getNotes()));
		return map;
	}

	private Map<String, Object> taxMap(PersonaTaxPayment row, Map<Long, String> families) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("title", nvl(row.getTitle()));
		map.put("type", row.getTaxType());
		map.put("account", nvl(row.getAccount()));
		map.put("fyStart", row.getFyStart());
		map.put("half", nvl(row.getHalf()));
		map.put("period", nvl(row.getPeriodLabel()));
		map.put("amount", row.getAmount());
		map.put("paidOn", PersonaCalc.dateText(row.getPaidOn()));
		map.put("nextDue", PersonaCalc.dateText(row.getNextDue()));
		map.put("notes", nvl(row.getNotes()));
		map.put("familyId", families.getOrDefault(row.getFamilyId(), row.getCode()));
		return map;
	}

	private Map<String, Object> utilMap(PersonaUtilityBill row, Map<Long, String> families) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("name", row.getName());
		map.put("type", nvl(row.getUtilityType()));
		map.put("account", nvl(row.getAccount()));
		map.put("amount", row.getAmount());
		map.put("cycle", nvl(row.getCycle()));
		map.put("validityDays", row.getValidityDays());
		map.put("startDate", PersonaCalc.dateText(row.getStartDate()));
		map.put("lastPaid", PersonaCalc.dateText(row.getLastPaid()));
		map.put("nextDue", PersonaCalc.dateText(row.getNextDue()));
		map.put("status", row.getStatus());
		map.put("notes", nvl(row.getNotes()));
		map.put("familyId", families.getOrDefault(row.getFamilyId(), row.getCode()));
		return map;
	}

	private Map<String, Object> subMap(PersonaSubscription row, Map<Long, String> families) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("name", row.getName());
		map.put("amount", row.getAmount());
		map.put("cycle", nvl(row.getCycle()));
		map.put("startDate", PersonaCalc.dateText(row.getStartDate()));
		map.put("lastPaid", PersonaCalc.dateText(row.getLastPaid()));
		map.put("nextDue", PersonaCalc.dateText(row.getNextDue()));
		map.put("category", nvl(row.getCategory()));
		map.put("status", row.getStatus());
		map.put("notes", nvl(row.getNotes()));
		map.put("familyId", families.getOrDefault(row.getFamilyId(), row.getCode()));
		return map;
	}

	private Map<String, Object> renewalMap(PersonaSubscriptionRenewal row, Map<Long, String> families) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("familyId", families.getOrDefault(row.getFamilyId(), ""));
		map.put("subId", nvl(row.getSubscriptionCode()));
		map.put("amount", row.getAmount());
		map.put("cycle", nvl(row.getCycle()));
		map.put("startDate", PersonaCalc.dateText(row.getStartDate()));
		map.put("lastPaid", PersonaCalc.dateText(row.getLastPaid()));
		map.put("nextDue", PersonaCalc.dateText(row.getNextDue()));
		map.put("loggedOn", PersonaCalc.dateText(row.getLoggedOn()));
		return map;
	}

	private Map<String, Object> expenseMap(PersonaExpense row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("title", row.getTitle());
		map.put("amount", row.getAmount());
		map.put("date", PersonaCalc.dateText(row.getExpenseDate()));
		map.put("category", nvl(row.getCategory()));
		map.put("subcategory", nvl(row.getSubcategory()));
		map.put("paymentMode", nvl(row.getPaymentMode()));
		map.put("notes", nvl(row.getNotes()));
		if (row.getSourceId() != null) {
			map.put("sourceId", row.getSourceId());
		}
		return map;
	}

	private Map<String, Object> purchaseMap(PersonaPurchase row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("title", row.getTitle());
		map.put("amount", row.getAmount());
		map.put("date", PersonaCalc.dateText(row.getPurchaseDate()));
		map.put("vendor", nvl(row.getVendor()));
		map.put("warrantyYears", row.getWarrantyYears());
		map.put("warrantyUntil", PersonaCalc.dateText(row.getWarrantyUntil()));
		map.put("returnStatus", row.getReturnStatus());
		map.put("returnDate", PersonaCalc.dateText(row.getReturnDate()));
		map.put("refundAmount", row.getRefundAmount());
		map.put("refundDate", PersonaCalc.dateText(row.getRefundDate()));
		map.put("notes", nvl(row.getNotes()));
		return map;
	}

	private Map<String, Object> documentMap(PersonaDocument row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("type", row.getDocType());
		map.put("name", row.getName());
		map.put("number", nvl(row.getNumber()));
		map.put("provider", nvl(row.getProvider()));
		map.put("amount", row.getAmount());
		map.put("issueDate", PersonaCalc.dateText(row.getIssueDate()));
		map.put("expiryDate", PersonaCalc.dateText(row.getExpiryDate()));
		map.put("notes", nvl(row.getNotes()));
		return map;
	}

	private Map<String, Object> rentalMap(PersonaRental row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("title", row.getTitle());
		map.put("tenant", nvl(row.getTenant()));
		map.put("phone", nvl(row.getPhone()));
		map.put("rentAmount", row.getRentAmount());
		map.put("amount", row.getAmount());
		map.put("rentTiming", row.getRentTiming());
		map.put("dueDay", row.getDueDay());
		map.put("agreementStart", PersonaCalc.dateText(row.getAgreementStart()));
		map.put("agreementMonths", row.getAgreementMonths());
		map.put("agreementEnd", PersonaCalc.dateText(row.getAgreementEnd()));
		map.put("status", row.getStatus());
		map.put("notes", nvl(row.getNotes()));
		String target = PersonaCalc.rentTargetMonth(row.getRentTiming());
		map.put("targetMonth", target);
		return map;
	}

	private Map<String, Object> rentPayMap(PersonaRentPayment row, Map<Long, String> rentals) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("rentalId", rentals.getOrDefault(row.getRentalId(), ""));
		map.put("month", row.getMonthKey());
		map.put("amount", row.getAmount());
		map.put("paidOn", PersonaCalc.dateText(row.getPaidOn()));
		return map;
	}

	private Map<String, Object> cardMap(PersonaCreditCard row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("name", row.getName());
		map.put("billingStartDay", row.getBillingStartDay());
		map.put("billingEndDay", row.getBillingEndDay());
		map.put("statementDay", row.getStatementDay());
		map.put("gracePeriodDays", row.getGracePeriodDays());
		map.put("notes", nvl(row.getNotes()));
		return map;
	}

	private Map<String, Object> ccPayMap(PersonaCcPayment row, Map<Long, String> cards) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("cardId", cards.getOrDefault(row.getCardId(), ""));
		map.put("periodKey", row.getPeriodKey());
		map.put("paidOn", PersonaCalc.dateText(row.getPaidOn()));
		if (row.isNoDue()) {
			map.put("noDue", true);
		}
		return map;
	}

	private Map<String, Object> reviewMap(PersonaCcStatementReview row, Map<Long, String> cards) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("cardId", cards.getOrDefault(row.getCardId(), ""));
		map.put("periodKey", row.getPeriodKey());
		map.put("reviewedOn", PersonaCalc.dateText(row.getReviewedOn()));
		return map;
	}

	private Map<String, Object> budgetMap(PersonaBudget row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("month", row.getMonthKey());
		map.put("category", row.getCategory());
		map.put("planned", row.getPlanned());
		return map;
	}

	private Map<String, Object> reminderMap(PersonaReminder row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("title", row.getTitle());
		map.put("dueDate", PersonaCalc.dateText(row.getDueDate()));
		map.put("notes", nvl(row.getNotes()));
		map.put("done", row.isDone());
		return map;
	}

	private Map<String, Object> todoMap(PersonaTodo row) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", row.getCode());
		map.put("title", row.getTitle());
		map.put("kind", row.getKind());
		map.put("dueDate", PersonaCalc.dateText(row.getDueDate()));
		map.put("amount", row.getAmount());
		map.put("notes", nvl(row.getNotes()));
		map.put("done", row.isDone());
		return map;
	}

	private Long userId(String username) {
		return users.requireByUsername(username).getId();
	}

	private String code(JsonNode node) {
		String value = text(node, "id");
		return value == null ? Long.toString(System.nanoTime(), 36) : value;
	}

	private String text(JsonNode node, String field) {
		if (node == null || node.isMissingNode() || node.isNull() || !node.has(field) || node.get(field).isNull()) {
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

	private LocalDate date(String value) {
		return PersonaCalc.parseDate(value);
	}

	private Instant instant(String value) {
		if (value == null) {
			return null;
		}
		try {
			return Instant.parse(value);
		}
		catch (Exception ex) {
			return null;
		}
	}

	private BigDecimal decimal(JsonNode node, String field) {
		if (node == null || !node.has(field) || node.get(field).isNull()) {
			return BigDecimal.ZERO;
		}
		try {
			return node.get(field).decimalValue();
		}
		catch (Exception ex) {
			return PersonaCalc.money(node.get(field).asText());
		}
	}

	private List<String> stringList(JsonNode node) {
		List<String> out = new ArrayList<>();
		if (node != null && node.isArray()) {
			node.forEach(item -> {
				String value = item.asText("");
				if (!value.isBlank()) {
					out.add(value);
				}
			});
		}
		return out;
	}
}
