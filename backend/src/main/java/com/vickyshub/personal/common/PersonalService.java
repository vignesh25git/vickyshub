package com.vickyshub.personal.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.personal.budget.Budget;
import com.vickyshub.personal.budget.BudgetDto;
import com.vickyshub.personal.budget.BudgetRepository;
import com.vickyshub.personal.budget.BudgetRowDto;
import com.vickyshub.personal.budget.BudgetViewDto;
import com.vickyshub.personal.card.CardCycleDto;
import com.vickyshub.personal.card.CcPayment;
import com.vickyshub.personal.card.CcPaymentDto;
import com.vickyshub.personal.card.CcPaymentRepository;
import com.vickyshub.personal.card.CcStatementReview;
import com.vickyshub.personal.card.CcStatementReviewDto;
import com.vickyshub.personal.card.CcStatementReviewRepository;
import com.vickyshub.personal.card.CreditCard;
import com.vickyshub.personal.card.CreditCardDto;
import com.vickyshub.personal.card.CreditCardRepository;
import com.vickyshub.personal.dashboard.GraphCategoryDto;
import com.vickyshub.personal.dashboard.GraphDayDto;
import com.vickyshub.personal.dashboard.GraphPointDto;
import com.vickyshub.personal.dashboard.PersonalBadgesDto;
import com.vickyshub.personal.dashboard.PersonalDashboardDto;
import com.vickyshub.personal.dashboard.PersonalEventDto;
import com.vickyshub.personal.dashboard.PersonalGraphsDto;
import com.vickyshub.personal.document.PersonalDocument;
import com.vickyshub.personal.document.PersonalDocumentDto;
import com.vickyshub.personal.document.PersonalDocumentRepository;
import com.vickyshub.personal.document.PersonalFileDto;
import com.vickyshub.personal.due.Due;
import com.vickyshub.personal.due.DueDto;
import com.vickyshub.personal.due.DueRepository;
import com.vickyshub.personal.expense.Expense;
import com.vickyshub.personal.expense.ExpenseCategory;
import com.vickyshub.personal.expense.ExpenseCategoryRepository;
import com.vickyshub.personal.expense.ExpenseDto;
import com.vickyshub.personal.expense.ExpenseRepository;
import com.vickyshub.personal.expense.ExpenseSubcategory;
import com.vickyshub.personal.expense.ExpenseSubcategoryRepository;
import com.vickyshub.personal.expense.PaymentMode;
import com.vickyshub.personal.expense.PaymentModeRepository;
import com.vickyshub.personal.purchase.PersonalPurchaseRepository;
import com.vickyshub.personal.purchase.Purchase;
import com.vickyshub.personal.purchase.PurchaseDto;
import com.vickyshub.personal.reminder.Reminder;
import com.vickyshub.personal.reminder.ReminderDto;
import com.vickyshub.personal.reminder.ReminderRepository;
import com.vickyshub.personal.rental.RentPayment;
import com.vickyshub.personal.rental.RentPaymentDto;
import com.vickyshub.personal.rental.RentPaymentRepository;
import com.vickyshub.personal.rental.Rental;
import com.vickyshub.personal.rental.RentalDto;
import com.vickyshub.personal.rental.RentalRepository;
import com.vickyshub.personal.setting.PersonalSettingRepository;
import com.vickyshub.personal.setting.Setting;
import com.vickyshub.personal.setting.SettingsDto;
import com.vickyshub.personal.subscription.Subscription;
import com.vickyshub.personal.subscription.SubscriptionDto;
import com.vickyshub.personal.subscription.SubscriptionFamily;
import com.vickyshub.personal.subscription.SubscriptionFamilyRepository;
import com.vickyshub.personal.subscription.SubscriptionRenewal;
import com.vickyshub.personal.subscription.SubscriptionRenewalDto;
import com.vickyshub.personal.subscription.SubscriptionRenewalRepository;
import com.vickyshub.personal.subscription.SubscriptionRepository;
import com.vickyshub.personal.tax.TaxDto;
import com.vickyshub.personal.tax.TaxFamily;
import com.vickyshub.personal.tax.TaxFamilyRepository;
import com.vickyshub.personal.tax.TaxPayment;
import com.vickyshub.personal.tax.TaxPaymentRepository;
import com.vickyshub.personal.todo.Todo;
import com.vickyshub.personal.todo.TodoDto;
import com.vickyshub.personal.todo.TodoRepository;
import com.vickyshub.personal.utility.UtilityBill;
import com.vickyshub.personal.utility.UtilityDto;
import com.vickyshub.personal.utility.UtilityBillRepository;
import com.vickyshub.personal.utility.UtilityFamily;
import com.vickyshub.personal.utility.UtilityFamilyRepository;
import com.vickyshub.service.UserService;

import jakarta.persistence.EntityManager;

@Service
public class PersonalService {

	private static final List<String> DEFAULT_CATEGORIES = List.of(
			"Food", "Travel", "Groceries", "Bills", "Tax", "Health", "Education", "Shopping", "Fuel", "Entertainment", "Other");
	private static final List<String> DEFAULT_MODES = List.of("Cash", "Card 1", "Card 2", "Amazon Pay");

	private final UserService users;
	private final EntityManager entityManager;
	private final PersonalMapper mapper;
	private final PersonalSettingRepository settings;
	private final ExpenseCategoryRepository categories;
	private final ExpenseSubcategoryRepository subcategories;
	private final PaymentModeRepository paymentModes;
	private final DueRepository dues;
	private final TaxFamilyRepository taxFamilies;
	private final TaxPaymentRepository taxes;
	private final UtilityFamilyRepository utilityFamilies;
	private final UtilityBillRepository utilities;
	private final SubscriptionFamilyRepository subscriptionFamilies;
	private final SubscriptionRepository subscriptions;
	private final SubscriptionRenewalRepository subscriptionRenewals;
	private final ExpenseRepository expenses;
	private final PersonalPurchaseRepository purchases;
	private final PersonalDocumentRepository documents;
	private final RentalRepository rentals;
	private final RentPaymentRepository rentPayments;
	private final CreditCardRepository cards;
	private final CcPaymentRepository ccPayments;
	private final CcStatementReviewRepository ccReviews;
	private final BudgetRepository budgets;
	private final ReminderRepository reminders;
	private final TodoRepository todos;

	public PersonalService(
			UserService users,
			EntityManager entityManager,
			PersonalMapper mapper,
			PersonalSettingRepository settings,
			ExpenseCategoryRepository categories,
			ExpenseSubcategoryRepository subcategories,
			PaymentModeRepository paymentModes,
			DueRepository dues,
			TaxFamilyRepository taxFamilies,
			TaxPaymentRepository taxes,
			UtilityFamilyRepository utilityFamilies,
			UtilityBillRepository utilities,
			SubscriptionFamilyRepository subscriptionFamilies,
			SubscriptionRepository subscriptions,
			SubscriptionRenewalRepository subscriptionRenewals,
			ExpenseRepository expenses,
			PersonalPurchaseRepository purchases,
			PersonalDocumentRepository documents,
			RentalRepository rentals,
			RentPaymentRepository rentPayments,
			CreditCardRepository cards,
			CcPaymentRepository ccPayments,
			CcStatementReviewRepository ccReviews,
			BudgetRepository budgets,
			ReminderRepository reminders,
			TodoRepository todos) {
		this.users = users;
		this.entityManager = entityManager;
		this.mapper = mapper;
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

	public PersonalDocumentDto document(String username) {
		return documentFor(userId(username));
	}

	public PersonalDashboardDto dashboard(String username) {
		PersonalDocumentDto doc = document(username);
		List<PersonalEventDto> events = upcomingEvents(doc);
		List<PersonalEventDto> overdue = events.stream().filter(e -> {
			Integer days = PersonalCalc.daysUntil(e.date());
			return days != null && days < 0 && !e.renewed();
		}).toList();
		List<PersonalEventDto> soon = events.stream().filter(e -> {
			Integer days = PersonalCalc.daysUntil(e.date());
			return days != null && days <= 7 && !e.renewed();
		}).toList();
		List<PersonalEventDto> attention = events.stream().filter(e -> {
			Integer days = PersonalCalc.daysUntil(e.date());
			return days != null && days <= 2 && !e.renewed();
		}).toList();
		String month = PersonalCalc.currentMonth();
		List<ExpenseDto> monthExpenses = list(doc.expenses()).stream()
				.filter(e -> month.equals(monthOf(e.date())))
				.toList();
		BigDecimal monthSpend = monthExpenses.stream().map(e -> mapper.money(e.amount())).reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal iOwe = list(doc.dues()).stream()
				.filter(d -> !"paid".equals(d.status()) && !"owed_to_me".equals(d.direction()))
				.map(d -> mapper.money(d.amount()))
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal owedMe = list(doc.dues()).stream()
				.filter(d -> !"paid".equals(d.status()) && "owed_to_me".equals(d.direction()))
				.map(d -> mapper.money(d.amount()))
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		List<SubscriptionDto> activeSubs = list(doc.subscriptions()).stream().filter(this::currentSub).toList();
		double subMonthly = activeSubs.stream()
				.mapToDouble(s -> PersonalCalc.monthlySubAmount(s.cycle(), mapper.money(s.amount())))
				.sum();
		List<UtilityDto> activeUtils = list(doc.utilities()).stream().filter(this::currentUtil).toList();
		BudgetViewDto budget = budget(username, month);
		PersonalBadgesDto badges = new PersonalBadgesDto(
				list(doc.dues()).stream().filter(d -> !"paid".equals(d.status())).count(),
				list(doc.taxes()).stream().anyMatch(t -> Boolean.TRUE.equals(t.current()) && within(t.nextDue(), 14)),
				activeSubs.stream().filter(s -> within(s.nextDue(), 7)).count(),
				activeSubs.stream().anyMatch(s -> overdueDate(s.nextDue())),
				activeUtils.stream().filter(u -> within(u.nextDue(), 7)).count(),
				activeUtils.stream().anyMatch(u -> overdueDate(u.nextDue())),
				list(doc.reminders()).stream().anyMatch(r -> !Boolean.TRUE.equals(r.done()) && dueOrOverdue(r.dueDate())),
				list(doc.todos()).stream().filter(t -> !Boolean.TRUE.equals(t.done())).count(),
				list(doc.rentals()).stream().anyMatch(r -> {
					Integer days = PersonalCalc.daysUntil(r.agreementEnd());
					return days != null && days <= 30;
				}),
				list(doc.creditCards()).stream().filter(c -> c.openCycle() != null && !Boolean.TRUE.equals(c.cyclePaid())
						&& within(c.openCycle().dueDate(), 7)).count(),
				list(doc.creditCards()).stream().anyMatch(c -> c.openCycle() != null && !Boolean.TRUE.equals(c.cyclePaid())
						&& overdueDate(c.openCycle().dueDate())),
				budget.over());
		return new PersonalDashboardDto(
				overdue.size(),
				soon.size(),
				iOwe,
				owedMe,
				monthSpend,
				monthExpenses.size(),
				Math.round(subMonthly),
				activeSubs.size(),
				attention.stream().limit(6).toList(),
				events,
				badges,
				isEmpty(doc));
	}

	public BudgetViewDto budget(String username, String month) {
		PersonalDocumentDto doc = document(username);
		String ym = month == null || month.isBlank() ? PersonalCalc.currentMonth() : month;
		Set<String> cats = new LinkedHashSet<>();
		if (doc.settings() != null && doc.settings().categories() != null) {
			cats.addAll(doc.settings().categories());
		}
		list(doc.expenses()).stream().filter(e -> ym.equals(monthOf(e.date())))
				.forEach(e -> cats.add(mapper.or(e.category(), "Other")));
		list(doc.budgets()).stream().filter(b -> ym.equals(b.month())).forEach(b -> cats.add(b.category()));
		List<BudgetRowDto> rows = new ArrayList<>();
		BigDecimal plannedTotal = BigDecimal.ZERO;
		BigDecimal actualTotal = BigDecimal.ZERO;
		int overCount = 0;
		for (String cat : cats.stream().sorted().toList()) {
			BigDecimal planned = list(doc.budgets()).stream()
					.filter(b -> ym.equals(b.month()) && cat.equals(b.category()))
					.map(b -> mapper.money(b.planned()))
					.findFirst()
					.orElse(BigDecimal.ZERO);
			BigDecimal actual = list(doc.expenses()).stream()
					.filter(e -> ym.equals(monthOf(e.date())) && cat.equals(mapper.or(e.category(), "Other")))
					.map(e -> mapper.money(e.amount()))
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			plannedTotal = plannedTotal.add(planned);
			actualTotal = actualTotal.add(actual);
			boolean over = planned.compareTo(BigDecimal.ZERO) > 0 && actual.compareTo(planned) > 0;
			if (over) {
				overCount += 1;
			}
			int usedPct = planned.compareTo(BigDecimal.ZERO) > 0
					? actual.multiply(BigDecimal.valueOf(100)).divide(planned, 0, RoundingMode.HALF_UP).intValue()
					: 0;
			rows.add(new BudgetRowDto(cat, planned, actual, actual.subtract(planned), usedPct, over));
		}
		return new BudgetViewDto(ym, plannedTotal, actualTotal, overCount, overCount > 0, rows);
	}

	public PersonalGraphsDto graphs(String username, String month) {
		PersonalDocumentDto doc = document(username);
		String ym = month == null || month.isBlank() ? PersonalCalc.currentMonth() : month;
		List<ExpenseDto> monthList = list(doc.expenses()).stream().filter(e -> ym.equals(monthOf(e.date()))).toList();
		BigDecimal monthTotal = monthList.stream().map(e -> mapper.money(e.amount())).reduce(BigDecimal.ZERO, BigDecimal::add);
		List<GraphPointDto> monthly = new ArrayList<>();
		YearMonth cursor = YearMonth.parse(PersonalCalc.currentMonth()).minusMonths(11);
		BigDecimal yearTotal = BigDecimal.ZERO;
		for (int i = 0; i < 12; i++) {
			String key = cursor.plusMonths(i).toString();
			BigDecimal value = list(doc.expenses()).stream()
					.filter(e -> key.equals(monthOf(e.date())))
					.map(e -> mapper.money(e.amount()))
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			yearTotal = yearTotal.add(value);
			monthly.add(new GraphPointDto(key, value, key.equals(ym)));
		}
		Map<String, BigDecimal> byCat = new LinkedHashMap<>();
		monthList.forEach(e -> {
			String cat = mapper.or(e.category(), "Other");
			byCat.put(cat, byCat.getOrDefault(cat, BigDecimal.ZERO).add(mapper.money(e.amount())));
		});
		List<GraphCategoryDto> categoriesOut = byCat.entrySet().stream()
				.sorted((a, b) -> b.getValue().compareTo(a.getValue()))
				.map(entry -> new GraphCategoryDto(entry.getKey(), entry.getValue()))
				.toList();
		int days = YearMonth.parse(ym).lengthOfMonth();
		List<GraphDayDto> daily = new ArrayList<>();
		BigDecimal peak = BigDecimal.ZERO;
		int peakDay = 0;
		for (int day = 1; day <= days; day++) {
			String suffix = String.format("%02d", day);
			BigDecimal value = monthList.stream()
					.filter(e -> e.date() != null && e.date().length() >= 10 && e.date().substring(8, 10).equals(suffix))
					.map(e -> mapper.money(e.amount()))
					.reduce(BigDecimal.ZERO, BigDecimal::add);
			if (value.compareTo(peak) > 0) {
				peak = value;
				peakDay = day;
			}
			daily.add(new GraphDayDto(day, value));
		}
		return new PersonalGraphsDto(ym, monthTotal, monthList.size(), yearTotal, monthly, categoriesOut, daily, peakDay, peak);
	}

	public List<DueDto> dues(String username) { return document(username).dues(); }
	public List<TodoDto> todos(String username) { return document(username).todos(); }
	public List<TaxDto> taxes(String username) { return document(username).taxes(); }
	public List<UtilityDto> utilities(String username) { return document(username).utilities(); }
	public List<SubscriptionDto> subscriptions(String username) { return document(username).subscriptions(); }
	public List<ExpenseDto> expenses(String username) { return document(username).expenses(); }
	public List<PurchaseDto> purchases(String username) { return document(username).purchases(); }
	public List<PersonalFileDto> files(String username) { return document(username).documents(); }
	public List<RentalDto> rentals(String username) { return document(username).rentals(); }
	public List<CreditCardDto> cards(String username) { return document(username).creditCards(); }
	public List<ReminderDto> reminders(String username) { return document(username).reminders(); }
	public SettingsDto settingsView(String username) { return document(username).settings(); }

	@Transactional
	public PersonalDocumentDto replaceFromBackup(String username, PersonalDocumentDto root) {
		migrate(username, root);
		return document(username);
	}

	@Transactional
	public void migrate(String username, PersonalDocumentDto root) {
		Long userId = userId(username);
		clear(userId);
		if (root == null) {
			seedDefaults(userId, null);
			return;
		}
		seedDefaults(userId, root.settings());
		list(root.dues()).forEach(dto -> createDue(username, dto));
		list(root.taxes()).forEach(dto -> createTax(username, dto));
		list(root.utilities()).forEach(dto -> createUtility(username, dto));
		list(root.subscriptions()).forEach(dto -> createSubscription(username, dto));
		list(root.subRenewalLog()).forEach(dto -> createRenewal(username, dto));
		list(root.expenses()).forEach(dto -> {
			if (dto != null && dto.date() != null && !dto.date().isBlank()) {
				createExpense(username, dto);
			}
		});
		list(root.purchases()).forEach(dto -> createPurchase(username, dto));
		list(root.documents()).forEach(dto -> createFile(username, dto));
		list(root.rentals()).forEach(dto -> createRental(username, dto));
		list(root.rentPayments()).forEach(dto -> createRentPayment(username, dto));
		list(root.creditCards()).forEach(dto -> createCard(username, dto));
		list(root.ccPayments()).forEach(dto -> createCcPayment(username, dto));
		list(root.ccStmtReviews()).forEach(dto -> createReview(username, dto));
		list(root.budgets()).forEach(dto -> createBudget(username, dto));
		list(root.reminders()).forEach(dto -> createReminder(username, dto));
		list(root.todos()).forEach(dto -> createTodo(username, dto));
	}

	@Transactional
	public DueDto createDue(String username, DueDto dto) {
		Due row = new Due();
		row.setUserId(userId(username));
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applyDue(row, dto);
		return mapper.toDue(dues.save(row));
	}

	@Transactional
	public DueDto updateDue(String username, String code, DueDto dto) {
		Due row = dues.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Due"));
		applyDue(row, dto);
		return mapper.toDue(dues.save(row));
	}

	@Transactional
	public void deleteDue(String username, String code) {
		dues.delete(dues.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Due")));
	}

	@Transactional
	public TaxDto createTax(String username, TaxDto dto) {
		Long userId = userId(username);
		TaxPayment row = new TaxPayment();
		row.setUserId(userId);
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applyTax(row, dto, userId);
		TaxPayment saved = taxes.save(row);
		return mapper.toTax(saved, familyCode(taxFamilies, saved.getFamilyId(), saved.getCode()), true);
	}

	@Transactional
	public TaxDto updateTax(String username, String code, TaxDto dto) {
		Long userId = userId(username);
		TaxPayment row = taxes.findByUserIdAndCode(userId, code).orElseThrow(() -> missing("Tax payment"));
		applyTax(row, dto, userId);
		TaxPayment saved = taxes.save(row);
		return mapper.toTax(saved, familyCode(taxFamilies, saved.getFamilyId(), saved.getCode()), true);
	}

	@Transactional
	public void deleteTax(String username, String code) {
		Long userId = userId(username);
		TaxPayment row = taxes.findByUserIdAndCode(userId, code).orElseThrow(() -> missing("Tax payment"));
		Long familyId = row.getFamilyId();
		taxes.delete(row);
		entityManager.flush();
		if (taxes.findByUserIdOrderByIdDesc(userId).stream().noneMatch(item -> familyId.equals(item.getFamilyId()))) {
			taxFamilies.findById(familyId).ifPresent(taxFamilies::delete);
		}
	}

	@Transactional
	public UtilityDto createUtility(String username, UtilityDto dto) {
		Long userId = userId(username);
		UtilityBill row = new UtilityBill();
		row.setUserId(userId);
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applyUtility(row, dto, userId);
		UtilityBill saved = utilities.save(row);
		return mapper.toUtility(saved, familyCode(utilityFamilies, saved.getFamilyId(), saved.getCode()), "current");
	}

	@Transactional
	public UtilityDto updateUtility(String username, String code, UtilityDto dto) {
		Long userId = userId(username);
		UtilityBill row = utilities.findByUserIdAndCode(userId, code).orElseThrow(() -> missing("Utility bill"));
		applyUtility(row, dto, userId);
		UtilityBill saved = utilities.save(row);
		return mapper.toUtility(saved, familyCode(utilityFamilies, saved.getFamilyId(), saved.getCode()), "current");
	}

	@Transactional
	public void deleteUtility(String username, String code) {
		Long userId = userId(username);
		UtilityBill row = utilities.findByUserIdAndCode(userId, code).orElseThrow(() -> missing("Utility bill"));
		Long familyId = row.getFamilyId();
		utilities.delete(row);
		entityManager.flush();
		if (utilities.findByUserIdOrderByIdDesc(userId).stream().noneMatch(item -> familyId.equals(item.getFamilyId()))) {
			utilityFamilies.findById(familyId).ifPresent(utilityFamilies::delete);
		}
	}

	@Transactional
	public SubscriptionDto createSubscription(String username, SubscriptionDto dto) {
		Long userId = userId(username);
		Subscription row = new Subscription();
		row.setUserId(userId);
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applySubscription(row, dto, userId);
		Subscription saved = subscriptions.save(row);
		return mapper.toSubscription(saved, familyCode(subscriptionFamilies, saved.getFamilyId(), saved.getCode()));
	}

	@Transactional
	public SubscriptionDto updateSubscription(String username, String code, SubscriptionDto dto) {
		Long userId = userId(username);
		Subscription row = subscriptions.findByUserIdAndCode(userId, code).orElseThrow(() -> missing("Subscription"));
		applySubscription(row, dto, userId);
		Subscription saved = subscriptions.save(row);
		return mapper.toSubscription(saved, familyCode(subscriptionFamilies, saved.getFamilyId(), saved.getCode()));
	}

	@Transactional
	public void deleteSubscription(String username, String code) {
		Long userId = userId(username);
		Subscription row = subscriptions.findByUserIdAndCode(userId, code).orElseThrow(() -> missing("Subscription"));
		Long familyId = row.getFamilyId();
		subscriptions.delete(row);
		entityManager.flush();
		boolean used = subscriptions.findByUserIdOrderByIdDesc(userId).stream().anyMatch(item -> familyId.equals(item.getFamilyId()))
				|| subscriptionRenewals.findByUserIdOrderByIdDesc(userId).stream().anyMatch(item -> familyId.equals(item.getFamilyId()));
		if (!used) {
			subscriptionFamilies.findById(familyId).ifPresent(subscriptionFamilies::delete);
		}
	}

	@Transactional
	public SubscriptionRenewalDto createRenewal(String username, SubscriptionRenewalDto dto) {
		Long userId = userId(username);
		SubscriptionRenewal row = new SubscriptionRenewal();
		row.setUserId(userId);
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applyRenewal(row, dto, userId);
		SubscriptionRenewal saved = subscriptionRenewals.save(row);
		return mapper.toRenewal(saved, familyCode(subscriptionFamilies, saved.getFamilyId(), ""));
	}

	@Transactional
	public SubscriptionRenewalDto updateRenewal(String username, String code, SubscriptionRenewalDto dto) {
		Long userId = userId(username);
		SubscriptionRenewal row = subscriptionRenewals.findByUserIdAndCode(userId, code).orElseThrow(() -> missing("Subscription renewal"));
		applyRenewal(row, dto, userId);
		SubscriptionRenewal saved = subscriptionRenewals.save(row);
		return mapper.toRenewal(saved, familyCode(subscriptionFamilies, saved.getFamilyId(), ""));
	}

	@Transactional
	public void deleteRenewal(String username, String code) {
		subscriptionRenewals.delete(subscriptionRenewals.findByUserIdAndCode(userId(username), code)
				.orElseThrow(() -> missing("Subscription renewal")));
	}

	@Transactional
	public ExpenseDto createExpense(String username, ExpenseDto dto) {
		if (dto == null || dto.date() == null || dto.date().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Expense date is required");
		}
		Expense row = new Expense();
		row.setUserId(userId(username));
		row.setCode(mapper.code(dto.id()));
		applyExpense(row, dto);
		return mapper.toExpense(expenses.save(row));
	}

	@Transactional
	public ExpenseDto updateExpense(String username, String code, ExpenseDto dto) {
		if (dto == null || dto.date() == null || dto.date().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Expense date is required");
		}
		Expense row = expenses.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Expense"));
		applyExpense(row, dto);
		return mapper.toExpense(expenses.save(row));
	}

	@Transactional
	public void deleteExpense(String username, String code) {
		expenses.delete(expenses.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Expense")));
	}

	@Transactional
	public PurchaseDto createPurchase(String username, PurchaseDto dto) {
		Purchase row = new Purchase();
		row.setUserId(userId(username));
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applyPurchase(row, dto);
		return mapper.toPurchase(purchases.save(row));
	}

	@Transactional
	public PurchaseDto updatePurchase(String username, String code, PurchaseDto dto) {
		Purchase row = purchases.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Purchase"));
		applyPurchase(row, dto);
		return mapper.toPurchase(purchases.save(row));
	}

	@Transactional
	public void deletePurchase(String username, String code) {
		purchases.delete(purchases.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Purchase")));
	}

	@Transactional
	public PersonalFileDto createFile(String username, PersonalFileDto dto) {
		PersonalDocument row = new PersonalDocument();
		row.setUserId(userId(username));
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applyFile(row, dto);
		return mapper.toFile(documents.save(row));
	}

	@Transactional
	public PersonalFileDto updateFile(String username, String code, PersonalFileDto dto) {
		PersonalDocument row = documents.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Document"));
		applyFile(row, dto);
		return mapper.toFile(documents.save(row));
	}

	@Transactional
	public void deleteFile(String username, String code) {
		documents.delete(documents.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Document")));
	}

	@Transactional
	public RentalDto createRental(String username, RentalDto dto) {
		Rental row = new Rental();
		row.setUserId(userId(username));
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applyRental(row, dto);
		return mapper.toRental(rentals.save(row));
	}

	@Transactional
	public RentalDto updateRental(String username, String code, RentalDto dto) {
		Rental row = rentals.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Rental"));
		applyRental(row, dto);
		return mapper.toRental(rentals.save(row));
	}

	@Transactional
	public void deleteRental(String username, String code) {
		Long userId = userId(username);
		Rental row = rentals.findByUserIdAndCode(userId, code).orElseThrow(() -> missing("Rental"));
		rentPayments.findByUserIdOrderByIdDesc(userId).stream()
				.filter(pay -> row.getId().equals(pay.getRentalId()))
				.forEach(rentPayments::delete);
		rentals.delete(row);
	}

	@Transactional
	public RentPaymentDto createRentPayment(String username, RentPaymentDto dto) {
		Long userId = userId(username);
		RentPayment row = new RentPayment();
		row.setUserId(userId);
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applyRentPayment(row, dto, userId);
		RentPayment saved = rentPayments.save(row);
		return mapper.toRentPayment(saved, rentalCode(userId, saved.getRentalId()));
	}

	@Transactional
	public RentPaymentDto updateRentPayment(String username, String code, RentPaymentDto dto) {
		Long userId = userId(username);
		RentPayment row = rentPayments.findByUserIdAndCode(userId, code).orElseThrow(() -> missing("Rent payment"));
		applyRentPayment(row, dto, userId);
		RentPayment saved = rentPayments.save(row);
		return mapper.toRentPayment(saved, rentalCode(userId, saved.getRentalId()));
	}

	@Transactional
	public void deleteRentPayment(String username, String code) {
		rentPayments.delete(rentPayments.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Rent payment")));
	}

	@Transactional
	public CreditCardDto createCard(String username, CreditCardDto dto) {
		CreditCard row = new CreditCard();
		row.setUserId(userId(username));
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applyCard(row, dto);
		return mapper.toCard(cards.save(row), null, false);
	}

	@Transactional
	public CreditCardDto updateCard(String username, String code, CreditCardDto dto) {
		CreditCard row = cards.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Credit card"));
		applyCard(row, dto);
		return mapper.toCard(cards.save(row), null, false);
	}

	@Transactional
	public void deleteCard(String username, String code) {
		Long userId = userId(username);
		CreditCard row = cards.findByUserIdAndCode(userId, code).orElseThrow(() -> missing("Credit card"));
		ccPayments.findByUserIdOrderByIdDesc(userId).stream().filter(pay -> row.getId().equals(pay.getCardId())).forEach(ccPayments::delete);
		ccReviews.findByUserIdOrderByIdDesc(userId).stream().filter(review -> row.getId().equals(review.getCardId())).forEach(ccReviews::delete);
		cards.delete(row);
	}

	@Transactional
	public CcPaymentDto createCcPayment(String username, CcPaymentDto dto) {
		Long userId = userId(username);
		CcPayment row = new CcPayment();
		row.setUserId(userId);
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applyCcPayment(row, dto, userId);
		CcPayment saved = ccPayments.save(row);
		return mapper.toCcPayment(saved, cardCode(userId, saved.getCardId()));
	}

	@Transactional
	public CcPaymentDto updateCcPayment(String username, String code, CcPaymentDto dto) {
		Long userId = userId(username);
		CcPayment row = ccPayments.findByUserIdAndCode(userId, code).orElseThrow(() -> missing("Card payment"));
		applyCcPayment(row, dto, userId);
		CcPayment saved = ccPayments.save(row);
		return mapper.toCcPayment(saved, cardCode(userId, saved.getCardId()));
	}

	@Transactional
	public void deleteCcPayment(String username, String code) {
		ccPayments.delete(ccPayments.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Card payment")));
	}

	@Transactional
	public CcStatementReviewDto createReview(String username, CcStatementReviewDto dto) {
		Long userId = userId(username);
		CreditCard card = cards.findByUserIdAndCode(userId, dto == null ? null : dto.cardId())
				.orElseThrow(() -> missing("Credit card"));
		String period = mapper.or(dto.periodKey(), PersonalCalc.currentMonth());
		CcStatementReview row = ccReviews.findByUserIdAndCardIdAndPeriodKey(userId, card.getId(), period).orElseGet(CcStatementReview::new);
		row.setUserId(userId);
		row.setCardId(card.getId());
		row.setPeriodKey(period);
		row.setReviewedOn(mapper.date(dto.reviewedOn()));
		return mapper.toReview(ccReviews.save(row), card.getCode());
	}

	@Transactional
	public void deleteReview(String username, String cardCode, String periodKey) {
		Long userId = userId(username);
		CreditCard card = cards.findByUserIdAndCode(userId, cardCode).orElseThrow(() -> missing("Credit card"));
		CcStatementReview row = ccReviews.findByUserIdAndCardIdAndPeriodKey(userId, card.getId(), periodKey)
				.orElseThrow(() -> missing("Statement review"));
		ccReviews.delete(row);
	}

	@Transactional
	public BudgetDto createBudget(String username, BudgetDto dto) {
		Budget row = new Budget();
		row.setUserId(userId(username));
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applyBudget(row, dto);
		return mapper.toBudget(budgets.save(row));
	}

	@Transactional
	public BudgetDto updateBudget(String username, String code, BudgetDto dto) {
		Budget row = budgets.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Budget"));
		applyBudget(row, dto);
		return mapper.toBudget(budgets.save(row));
	}

	@Transactional
	public void deleteBudget(String username, String code) {
		budgets.delete(budgets.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Budget")));
	}

	@Transactional
	public ReminderDto createReminder(String username, ReminderDto dto) {
		Reminder row = new Reminder();
		row.setUserId(userId(username));
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applyReminder(row, dto);
		return mapper.toReminder(reminders.save(row));
	}

	@Transactional
	public ReminderDto updateReminder(String username, String code, ReminderDto dto) {
		Reminder row = reminders.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Reminder"));
		applyReminder(row, dto);
		return mapper.toReminder(reminders.save(row));
	}

	@Transactional
	public void deleteReminder(String username, String code) {
		reminders.delete(reminders.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Reminder")));
	}

	@Transactional
	public TodoDto createTodo(String username, TodoDto dto) {
		Todo row = new Todo();
		row.setUserId(userId(username));
		row.setCode(mapper.code(dto == null ? null : dto.id()));
		applyTodo(row, dto);
		return mapper.toTodo(todos.save(row));
	}

	@Transactional
	public TodoDto updateTodo(String username, String code, TodoDto dto) {
		Todo row = todos.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Todo"));
		applyTodo(row, dto);
		return mapper.toTodo(todos.save(row));
	}

	@Transactional
	public void deleteTodo(String username, String code) {
		todos.delete(todos.findByUserIdAndCode(userId(username), code).orElseThrow(() -> missing("Todo")));
	}

	@Transactional
	public SettingsDto saveSettings(String username, SettingsDto dto) {
		Long userId = userId(username);
		subcategories.deleteByUserId(userId);
		categories.deleteByUserId(userId);
		paymentModes.deleteByUserId(userId);
		settings.deleteByUserId(userId);
		entityManager.flush();
		seedDefaults(userId, dto);
		return settingsView(username);
	}

	private PersonalDocumentDto documentFor(Long userId) {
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

		List<TaxDto> taxRows = taxes.findByUserIdOrderByIdDesc(userId).stream()
				.map(row -> mapper.toTax(row, taxFamilyCodes.getOrDefault(row.getFamilyId(), row.getCode()), null))
				.toList();
		List<TaxDto> taxesOut = new ArrayList<>();
		for (TaxDto tax : taxRows) {
			List<TaxDto> family = taxRows.stream().filter(other -> mapper.nvl(tax.familyId()).equals(mapper.nvl(other.familyId()))).toList();
			taxesOut.add(new TaxDto(tax.id(), tax.title(), tax.type(), tax.account(), tax.fyStart(), tax.half(), tax.period(),
					tax.amount(), tax.paidOn(), tax.nextDue(), tax.notes(), tax.familyId(), PersonalCalc.currentTax(tax, family)));
		}
		List<UtilityDto> utilRows = utilities.findByUserIdOrderByIdDesc(userId).stream()
				.map(row -> mapper.toUtility(row, utilFamilyCodes.getOrDefault(row.getFamilyId(), row.getCode()), null))
				.toList();
		List<UtilityDto> utilsOut = new ArrayList<>();
		for (UtilityDto util : utilRows) {
			List<UtilityDto> family = utilRows.stream().filter(other -> mapper.nvl(util.familyId()).equals(mapper.nvl(other.familyId()))).toList();
			utilsOut.add(new UtilityDto(util.id(), util.name(), util.type(), util.account(), util.amount(), util.cycle(),
					util.validityDays(), util.startDate(), util.lastPaid(), util.nextDue(), util.status(), util.notes(),
					util.familyId(), PersonalCalc.utilRole(util, family)));
		}
		List<CcPaymentDto> ccPayRows = ccPayments.findByUserIdOrderByIdDesc(userId).stream()
				.map(row -> mapper.toCcPayment(row, cardCodes.getOrDefault(row.getCardId(), "")))
				.toList();
		List<CreditCardDto> cardRows = new ArrayList<>();
		for (CreditCard row : cards.findByUserIdOrderByIdDesc(userId)) {
			List<String> paid = ccPayRows.stream().filter(p -> row.getCode().equals(p.cardId())).map(CcPaymentDto::periodKey).toList();
			CardCycleDto cycle = PersonalCalc.openCycle(row.getCode(), row.getStatementDay(), row.getGracePeriodDays(),
					row.getBillingStartDay(), row.getBillingEndDay(), paid);
			cardRows.add(mapper.toCard(row, cycle, paid.contains(cycle.periodKey())));
		}
		return new PersonalDocumentDto(
				dues.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toDue).toList(),
				taxesOut,
				utilsOut,
				subscriptions.findByUserIdOrderByIdDesc(userId).stream()
						.map(row -> mapper.toSubscription(row, subFamilyCodes.getOrDefault(row.getFamilyId(), row.getCode()))).toList(),
				expenses.findByUserIdOrderByExpenseDateDescIdDesc(userId).stream().map(mapper::toExpense).toList(),
				purchases.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toPurchase).toList(),
				rentals.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toRental).toList(),
				rentPayments.findByUserIdOrderByIdDesc(userId).stream()
						.map(row -> mapper.toRentPayment(row, rentalCodes.getOrDefault(row.getRentalId(), ""))).toList(),
				subscriptionRenewals.findByUserIdOrderByIdDesc(userId).stream()
						.map(row -> mapper.toRenewal(row, subFamilyCodes.getOrDefault(row.getFamilyId(), ""))).toList(),
				cardRows,
				ccPayRows,
				ccReviews.findByUserIdOrderByIdDesc(userId).stream()
						.map(row -> mapper.toReview(row, cardCodes.getOrDefault(row.getCardId(), ""))).toList(),
				documents.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toFile).toList(),
				budgets.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toBudget).toList(),
				reminders.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toReminder).toList(),
				todos.findByUserIdOrderByIdDesc(userId).stream().map(mapper::toTodo).toList(),
				mapper.toSettings(
						settings.findById(userId).orElse(null),
						categories.findByUserIdOrderBySortOrderAscIdAsc(userId),
						subcategories.findByUserIdOrderBySortOrderAscIdAsc(userId),
						paymentModes.findByUserIdOrderBySortOrderAscIdAsc(userId)));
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

	private void seedDefaults(Long userId, SettingsDto settingsDto) {
		Setting setting = new Setting();
		setting.setUserId(userId);
		setting.setDarkMode(settingsDto != null && Boolean.TRUE.equals(settingsDto.darkMode()));
		setting.setAutoExport(settingsDto == null || settingsDto.autoExport() == null || Boolean.TRUE.equals(settingsDto.autoExport()));
		setting.setLastAutoExport(settingsDto == null ? null : mapper.instant(settingsDto.lastAutoExport()));
		setting.setCurrency(settingsDto == null || settingsDto.currency() == null || settingsDto.currency().isBlank() ? "INR" : settingsDto.currency());
		settings.save(setting);

		List<String> cats = settingsDto == null || settingsDto.categories() == null || settingsDto.categories().isEmpty()
				? new ArrayList<>(DEFAULT_CATEGORIES)
				: settingsDto.categories();
		Map<String, Long> catIds = new LinkedHashMap<>();
		int order = 0;
		for (String name : cats) {
			if (name == null || name.isBlank()) {
				continue;
			}
			ExpenseCategory row = new ExpenseCategory();
			row.setUserId(userId);
			row.setName(name);
			row.setSortOrder(order++);
			categories.save(row);
			catIds.put(name, row.getId());
		}
		if (settingsDto != null && settingsDto.subcategories() != null) {
			settingsDto.subcategories().forEach((category, names) -> {
				Long categoryId = catIds.get(category);
				if (categoryId == null || names == null) {
					return;
				}
				int subOrder = 0;
				for (String name : names) {
					if (name == null || name.isBlank()) {
						continue;
					}
					ExpenseSubcategory row = new ExpenseSubcategory();
					row.setUserId(userId);
					row.setCategoryId(categoryId);
					row.setName(name);
					row.setSortOrder(subOrder++);
					subcategories.save(row);
				}
			});
		}
		List<String> modes = settingsDto == null || settingsDto.paymentModes() == null || settingsDto.paymentModes().isEmpty()
				? new ArrayList<>(DEFAULT_MODES)
				: settingsDto.paymentModes();
		int modeOrder = 0;
		for (String name : modes) {
			if (name == null || name.isBlank()) {
				continue;
			}
			PaymentMode row = new PaymentMode();
			row.setUserId(userId);
			row.setName(name);
			row.setSortOrder(modeOrder++);
			paymentModes.save(row);
		}
	}

	private void applyDue(Due row, DueDto dto) {
		row.setTitle(mapper.or(dto == null ? null : dto.title(), "Due"));
		row.setPerson(mapper.blank(dto == null ? null : dto.person()));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setDirection(mapper.or(dto == null ? null : dto.direction(), "i_owe"));
		row.setDueDate(mapper.date(dto == null ? null : dto.dueDate()));
		row.setStatus(mapper.or(dto == null ? null : dto.status(), "open"));
		row.setPaidOn(mapper.date(dto == null ? null : dto.paidOn()));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	private void applyTax(TaxPayment row, TaxDto dto, Long userId) {
		String type = mapper.or(dto == null ? null : dto.type(), "Other");
		String familyCode = mapper.or(dto == null ? null : dto.familyId(), row.getCode());
		TaxFamily family = taxFamilies.findByUserIdAndCode(userId, familyCode).orElseGet(() -> {
			TaxFamily created = new TaxFamily();
			created.setUserId(userId);
			created.setCode(familyCode);
			created.setTaxType(type);
			created.setAccount(mapper.or(dto == null ? null : dto.account(), ""));
			return taxFamilies.save(created);
		});
		Integer fyStart = dto == null || dto.fyStart() == null
				? PersonalCalc.indianFyStartYear(mapper.date(dto == null ? null : dto.paidOn()))
				: dto.fyStart();
		String half = PersonalCalc.halfYearTax(type) ? mapper.or(dto == null ? null : dto.half(), "") : "";
		row.setFamilyId(family.getId());
		row.setTitle(mapper.blank(dto == null ? null : dto.title()));
		row.setTaxType(type);
		row.setAccount(mapper.blank(dto == null ? null : dto.account()));
		row.setFyStart(fyStart);
		row.setHalf(half);
		String period = dto == null ? null : dto.period();
		row.setPeriodLabel(period == null || period.isBlank() ? PersonalCalc.taxPeriodLabel(fyStart, half, type) : period);
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setPaidOn(mapper.date(dto == null ? null : dto.paidOn()));
		row.setNextDue(mapper.date(dto == null ? null : dto.nextDue()));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	private void applyUtility(UtilityBill row, UtilityDto dto, Long userId) {
		String familyCode = mapper.or(dto == null ? null : dto.familyId(), row.getCode());
		UtilityFamily family = utilityFamilies.findByUserIdAndCode(userId, familyCode).orElseGet(() -> {
			UtilityFamily created = new UtilityFamily();
			created.setUserId(userId);
			created.setCode(familyCode);
			created.setName(mapper.or(dto == null ? null : dto.name(), "Utility bill"));
			created.setUtilityType(mapper.blank(dto == null ? null : dto.type()));
			created.setAccount(mapper.blank(dto == null ? null : dto.account()));
			return utilityFamilies.save(created);
		});
		String cycle = mapper.or(dto == null ? null : dto.cycle(), "prepaid");
		int days = dto == null || dto.validityDays() == null ? 0 : dto.validityDays();
		if (days <= 0 && "prepaid30".equals(cycle)) {
			days = 30;
		}
		LocalDate start = mapper.date(mapper.or(dto == null ? null : dto.startDate(), dto == null ? null : dto.lastPaid()));
		LocalDate next = mapper.date(dto == null ? null : dto.nextDue());
		if (next == null) {
			next = PersonalCalc.nextFromCycle(start, cycle, days);
		}
		row.setFamilyId(family.getId());
		row.setName(mapper.or(dto == null ? null : dto.name(), "Utility bill"));
		row.setUtilityType(mapper.blank(dto == null ? null : dto.type()));
		row.setAccount(mapper.blank(dto == null ? null : dto.account()));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setCycle(cycle);
		row.setValidityDays(days);
		row.setStartDate(start);
		row.setLastPaid(mapper.date(mapper.or(dto == null ? null : dto.lastPaid(), dto == null ? null : dto.startDate())));
		row.setNextDue(next);
		row.setStatus(mapper.or(dto == null ? null : dto.status(), "active"));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	private void applySubscription(Subscription row, SubscriptionDto dto, Long userId) {
		String familyCode = mapper.or(dto == null ? null : dto.familyId(), row.getCode());
		SubscriptionFamily family = subscriptionFamilies.findByUserIdAndCode(userId, familyCode).orElseGet(() -> {
			SubscriptionFamily created = new SubscriptionFamily();
			created.setUserId(userId);
			created.setCode(familyCode);
			created.setName(mapper.or(dto == null ? null : dto.name(), "Subscription"));
			created.setCategory(mapper.or(dto == null ? null : dto.category(), "Entertainment"));
			return subscriptionFamilies.save(created);
		});
		String cycle = mapper.or(dto == null ? null : dto.cycle(), "monthly");
		LocalDate start = mapper.date(mapper.or(dto == null ? null : dto.startDate(), dto == null ? null : dto.lastPaid()));
		LocalDate next = mapper.date(dto == null ? null : dto.nextDue());
		if (next == null) {
			next = PersonalCalc.nextFromCycle(start, cycle, 0);
		}
		row.setFamilyId(family.getId());
		row.setName(mapper.or(dto == null ? null : dto.name(), "Subscription"));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setCycle(cycle);
		row.setStartDate(start);
		row.setLastPaid(mapper.date(mapper.or(dto == null ? null : dto.lastPaid(), dto == null ? null : dto.startDate())));
		row.setNextDue(PersonalCalc.oneTime(cycle) ? null : next);
		row.setCategory(mapper.or(dto == null ? null : dto.category(), "Entertainment"));
		row.setStatus(mapper.or(dto == null ? null : dto.status(), "active"));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	private void applyRenewal(SubscriptionRenewal row, SubscriptionRenewalDto dto, Long userId) {
		String familyCode = mapper.or(dto == null ? null : dto.familyId(), dto == null ? null : dto.subId());
		if (familyCode == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Subscription renewal is missing a family");
		}
		SubscriptionFamily family = subscriptionFamilies.findByUserIdAndCode(userId, familyCode).orElseGet(() -> {
			SubscriptionFamily created = new SubscriptionFamily();
			created.setUserId(userId);
			created.setCode(familyCode);
			created.setName("Subscription");
			created.setCategory("Entertainment");
			return subscriptionFamilies.save(created);
		});
		row.setFamilyId(family.getId());
		row.setSubscriptionCode(mapper.blank(dto.subId()));
		row.setAmount(mapper.money(dto.amount()));
		row.setCycle(mapper.blank(dto.cycle()));
		row.setStartDate(mapper.date(dto.startDate()));
		row.setLastPaid(mapper.date(dto.lastPaid()));
		row.setNextDue(mapper.date(dto.nextDue()));
		row.setLoggedOn(mapper.date(dto.loggedOn()));
	}

	private void applyExpense(Expense row, ExpenseDto dto) {
		row.setTitle(mapper.or(dto.title(), "Expense"));
		row.setAmount(mapper.money(dto.amount()));
		row.setExpenseDate(mapper.date(dto.date()));
		row.setCategory(mapper.or(dto.category(), "Other"));
		row.setSubcategory(mapper.blank(dto.subcategory()));
		row.setPaymentMode(mapper.blank(dto.paymentMode()));
		row.setNotes(mapper.blank(dto.notes()));
		row.setSourceId(mapper.blank(dto.sourceId()));
	}

	private void applyPurchase(Purchase row, PurchaseDto dto) {
		LocalDate day = mapper.date(dto == null ? null : dto.date());
		BigDecimal years = dto == null ? null : dto.warrantyYears();
		LocalDate until = mapper.date(dto == null ? null : dto.warrantyUntil());
		if (until == null) {
			until = PersonalCalc.addYears(day, years);
		}
		row.setTitle(mapper.or(dto == null ? null : dto.title(), "Purchase"));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setPurchaseDate(day);
		row.setVendor(mapper.blank(dto == null ? null : dto.vendor()));
		row.setWarrantyYears(years);
		row.setWarrantyUntil(until);
		row.setReturnStatus(mapper.or(dto == null ? null : dto.returnStatus(), "kept"));
		row.setReturnDate(mapper.date(dto == null ? null : dto.returnDate()));
		row.setRefundAmount(mapper.money(dto == null ? null : dto.refundAmount()));
		row.setRefundDate(mapper.date(dto == null ? null : dto.refundDate()));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	private void applyFile(PersonalDocument row, PersonalFileDto dto) {
		row.setDocType(mapper.or(dto == null ? null : dto.type(), "Other"));
		row.setName(mapper.or(dto == null ? null : dto.name(), row.getDocType()));
		row.setNumber(mapper.blank(dto == null ? null : dto.number()));
		row.setProvider(mapper.blank(dto == null ? null : dto.provider()));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setIssueDate(mapper.date(dto == null ? null : dto.issueDate()));
		row.setExpiryDate(mapper.date(dto == null ? null : dto.expiryDate()));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	private void applyRental(Rental row, RentalDto dto) {
		LocalDate start = mapper.date(dto == null ? null : dto.agreementStart());
		Integer months = dto == null ? null : dto.agreementMonths();
		LocalDate end = mapper.date(dto == null ? null : dto.agreementEnd());
		if (end == null && start != null && months != null && months > 0) {
			end = PersonalCalc.addMonths(start, months);
		}
		BigDecimal rent = dto != null && dto.rentAmount() != null ? dto.rentAmount() : mapper.money(dto == null ? null : dto.amount());
		BigDecimal amount = dto != null && dto.amount() != null ? dto.amount() : rent;
		row.setTitle(mapper.or(dto == null ? null : dto.title(), "Rental"));
		row.setTenant(mapper.blank(dto == null ? null : dto.tenant()));
		row.setPhone(mapper.blank(dto == null ? null : dto.phone()));
		row.setRentAmount(rent);
		row.setAmount(amount);
		row.setRentTiming(mapper.or(dto == null ? null : dto.rentTiming(), "upfront"));
		row.setDueDay(mapper.day(dto == null ? null : dto.dueDay(), 1));
		row.setAgreementStart(start);
		row.setAgreementMonths(months);
		row.setAgreementEnd(end);
		row.setStatus(mapper.or(dto == null ? null : dto.status(), "active"));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	private void applyRentPayment(RentPayment row, RentPaymentDto dto, Long userId) {
		Rental rental = rentals.findByUserIdAndCode(userId, dto == null ? null : dto.rentalId())
				.orElseThrow(() -> missing("Rental"));
		row.setRentalId(rental.getId());
		row.setMonthKey(mapper.or(dto.month(), PersonalCalc.currentMonth()));
		row.setAmount(mapper.money(dto.amount()));
		row.setPaidOn(mapper.date(dto.paidOn()));
	}

	private void applyCard(CreditCard row, CreditCardDto dto) {
		row.setName(mapper.or(dto == null ? null : dto.name(), "Credit card"));
		row.setBillingStartDay(mapper.day(dto == null ? null : dto.billingStartDay(), 1));
		row.setBillingEndDay(mapper.day(dto == null ? null : dto.billingEndDay(), 1));
		row.setStatementDay(mapper.day(dto == null ? null : dto.statementDay(), 18));
		int grace = dto == null || dto.gracePeriodDays() == null ? 18 : dto.gracePeriodDays();
		row.setGracePeriodDays(grace > 0 ? grace : 18);
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
	}

	private void applyCcPayment(CcPayment row, CcPaymentDto dto, Long userId) {
		CreditCard card = cards.findByUserIdAndCode(userId, dto == null ? null : dto.cardId())
				.orElseThrow(() -> missing("Credit card"));
		row.setCardId(card.getId());
		row.setPeriodKey(mapper.or(dto.periodKey(), PersonalCalc.currentMonth()));
		row.setPaidOn(mapper.date(dto.paidOn()));
		row.setNoDue(Boolean.TRUE.equals(dto.noDue()));
	}

	private void applyBudget(Budget row, BudgetDto dto) {
		row.setMonthKey(mapper.or(dto == null ? null : dto.month(), PersonalCalc.currentMonth()));
		row.setCategory(mapper.or(dto == null ? null : dto.category(), "Other"));
		row.setPlanned(mapper.money(dto == null ? null : dto.planned()));
	}

	private void applyReminder(Reminder row, ReminderDto dto) {
		row.setTitle(mapper.or(dto == null ? null : dto.title(), "Reminder"));
		row.setDueDate(mapper.date(dto == null ? null : dto.dueDate()));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
		row.setDone(dto != null && Boolean.TRUE.equals(dto.done()));
	}

	private void applyTodo(Todo row, TodoDto dto) {
		row.setTitle(mapper.or(dto == null ? null : dto.title(), "Todo"));
		row.setKind(mapper.or(dto == null ? null : dto.kind(), "todo"));
		row.setDueDate(mapper.date(dto == null ? null : dto.dueDate()));
		row.setAmount(mapper.money(dto == null ? null : dto.amount()));
		row.setNotes(mapper.blank(dto == null ? null : dto.notes()));
		row.setDone(dto != null && Boolean.TRUE.equals(dto.done()));
	}

	private List<PersonalEventDto> upcomingEvents(PersonalDocumentDto doc) {
		List<PersonalEventDto> items = new ArrayList<>();
		list(doc.dues()).stream().filter(d -> !"paid".equals(d.status()) && notBlank(d.dueDate())).forEach(d -> items.add(event(
				d.dueDate(), d.title(),
				("owed_to_me".equals(d.direction()) ? "Owed to you" : "You owe") + " · " + d.amount(),
				"Due", false)));
		list(doc.taxes()).stream().filter(t -> Boolean.TRUE.equals(t.current()) && notBlank(t.nextDue())).forEach(t -> items.add(event(
				t.nextDue(), mapper.or(t.title(), t.type()),
				"Tax next due · last paid " + t.amount(), "Tax", false)));
		list(doc.subscriptions()).stream().filter(this::currentSub).filter(s -> notBlank(s.nextDue())).forEach(s -> items.add(event(
				s.nextDue(), s.name(),
				"Subscription · " + s.amount() + " / " + mapper.or(s.cycle(), "monthly"), "Sub", false)));
		list(doc.utilities()).stream().filter(this::currentUtil).filter(u -> notBlank(u.nextDue())).forEach(u -> {
			boolean renewed = list(doc.utilities()).stream().anyMatch(other ->
					mapper.nvl(u.familyId()).equals(mapper.nvl(other.familyId())) && "upcoming".equals(other.role()));
			items.add(event(u.nextDue(), u.name(), mapper.or(u.type(), "Utility") + " · " + u.amount(), "Utility", renewed));
		});
		list(doc.documents()).stream().filter(d -> notBlank(d.expiryDate())).forEach(d -> items.add(event(
				d.expiryDate(), mapper.or(d.name(), d.type()), d.type(), "Document", false)));
		list(doc.reminders()).stream().filter(r -> !Boolean.TRUE.equals(r.done()) && notBlank(r.dueDate())).forEach(r -> items.add(event(
				r.dueDate(), r.title(), mapper.or(r.notes(), "Reminder"), "Reminder", false)));
		list(doc.todos()).stream().filter(t -> !Boolean.TRUE.equals(t.done()) && notBlank(t.dueDate())).forEach(t -> items.add(event(
				t.dueDate(), t.title(),
				"buy".equals(t.kind()) ? "Buy list" : mapper.or(t.notes(), "Todo"),
				"buy".equals(t.kind()) ? "Buy" : "Todo", false)));
		list(doc.creditCards()).forEach(c -> {
			if (Boolean.TRUE.equals(c.cyclePaid()) || c.openCycle() == null) {
				return;
			}
			items.add(event(c.openCycle().dueDate(), c.name(), "Credit card · statement " + c.openCycle().statementDate(), "Card", false));
		});
		items.sort((a, b) -> mapper.nvl(a.date()).compareTo(mapper.nvl(b.date())));
		return items;
	}

	private PersonalEventDto event(String date, String title, String sub, String kind, boolean renewed) {
		return new PersonalEventDto(date == null ? "" : date, title == null ? "" : title, sub == null ? "" : sub, kind, renewed);
	}

	private boolean currentSub(SubscriptionDto sub) {
		String status = mapper.nvl(sub.status());
		return !"paused".equals(status) && !"ended".equals(status) && !"stopped".equals(status);
	}

	private boolean currentUtil(UtilityDto util) {
		String status = mapper.nvl(util.status());
		return !"paused".equals(status) && !"ended".equals(status) && !"stopped".equals(status) && !"superseded".equals(util.role());
	}

	private boolean isEmpty(PersonalDocumentDto doc) {
		return list(doc.dues()).isEmpty() && list(doc.taxes()).isEmpty() && list(doc.utilities()).isEmpty()
				&& list(doc.subscriptions()).isEmpty() && list(doc.expenses()).isEmpty() && list(doc.purchases()).isEmpty()
				&& list(doc.rentals()).isEmpty() && list(doc.creditCards()).isEmpty() && list(doc.documents()).isEmpty()
				&& list(doc.budgets()).isEmpty() && list(doc.reminders()).isEmpty() && list(doc.todos()).isEmpty();
	}

	private <T> List<T> list(List<T> value) {
		return value == null ? List.of() : value;
	}

	private boolean within(String date, int days) {
		Integer left = PersonalCalc.daysUntil(date);
		return left != null && left <= days;
	}

	private boolean overdueDate(String date) {
		Integer left = PersonalCalc.daysUntil(date);
		return left != null && left < 0;
	}

	private boolean dueOrOverdue(String date) {
		Integer left = PersonalCalc.daysUntil(date);
		return left != null && left <= 0;
	}

	private boolean notBlank(String value) {
		return value != null && !value.isBlank();
	}

	private String monthOf(String date) {
		return date != null && date.length() >= 7 ? date.substring(0, 7) : "";
	}

	private String familyCode(TaxFamilyRepository repo, Long id, String fallback) {
		return repo.findById(id).map(TaxFamily::getCode).orElse(fallback);
	}

	private String familyCode(UtilityFamilyRepository repo, Long id, String fallback) {
		return repo.findById(id).map(UtilityFamily::getCode).orElse(fallback);
	}

	private String familyCode(SubscriptionFamilyRepository repo, Long id, String fallback) {
		return repo.findById(id).map(SubscriptionFamily::getCode).orElse(fallback);
	}

	private String rentalCode(Long userId, Long id) {
		return rentals.findById(id).filter(row -> userId.equals(row.getUserId())).map(Rental::getCode).orElse("");
	}

	private String cardCode(Long userId, Long id) {
		return cards.findById(id).filter(row -> userId.equals(row.getUserId())).map(CreditCard::getCode).orElse("");
	}

	private ApiException missing(String label) {
		return new ApiException(HttpStatus.NOT_FOUND, label + " not found");
	}

	private Long userId(String username) {
		return users.requireByUsername(username).getId();
	}
}
