package com.vickyshub.personal.migration;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.entity.UserAccount;
import com.vickyshub.personal.budget.BudgetDto;
import com.vickyshub.personal.common.PersonalService;
import com.vickyshub.personal.document.PersonalDocumentDto;
import com.vickyshub.personal.due.DueDto;
import com.vickyshub.personal.expense.ExpenseDto;
import com.vickyshub.personal.purchase.PurchaseDto;
import com.vickyshub.personal.reminder.ReminderDto;
import com.vickyshub.personal.rental.RentalDto;
import com.vickyshub.personal.subscription.SubscriptionDto;
import com.vickyshub.personal.tax.TaxDto;
import com.vickyshub.personal.todo.TodoDto;
import com.vickyshub.personal.utility.UtilityDto;
import com.vickyshub.repository.UserAccountRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class PersonalMigrationService {

	private static final Logger log = LoggerFactory.getLogger(PersonalMigrationService.class);

	private final UserAccountRepository users;
	private final PersonalMigrationRunRepository runs;
	private final PersonalMigrationStatusService status;
	private final PersonalStateRepository states;
	private final PersonalService personal;
	private final JdbcTemplate jdbc;
	private final ObjectMapper mapper;

	public PersonalMigrationService(
			UserAccountRepository users,
			PersonalMigrationRunRepository runs,
			PersonalMigrationStatusService status,
			PersonalStateRepository states,
			PersonalService personal,
			JdbcTemplate jdbc,
			ObjectMapper mapper) {
		this.users = users;
		this.runs = runs;
		this.status = status;
		this.states = states;
		this.personal = personal;
		this.jdbc = jdbc;
		this.mapper = mapper;
	}

	public void migrateAll() {
		for (UserAccount user : users.findAll()) {
			try {
				migrateUser(user.getId());
			}
			catch (RuntimeException ex) {
				log.error("Personal migration stopped for user {}. Other users will still be tried.", user.getId(), ex);
			}
		}
	}

	public void migrateUser(Long userId) {
		PersonalMigrationRun existing = runs.findByUserId(userId).orElse(null);
		if (existing != null && "SUCCESS".equals(existing.getStatus())) {
			return;
		}
		PersonalMigrationRun run = null;
		List<PersonalMigrationSkip> skipRows = new ArrayList<>();
		try {
			run = status.start(userId);
			Result result = migrateInTransaction(userId, run.isJsonImportDone(), skipRows);
			status.saveSkips(run.getId(), skipRows);
			status.finish(run.getId(), "SUCCESS", "Personal migration finished", result.counts(), result.jsonImported());
		}
		catch (RuntimeException ex) {
			log.error("Personal migration failed for user {}", userId, ex);
			if (run != null) {
				try {
					status.saveSkips(run.getId(), skipRows);
					status.finish(run.getId(), "FAILED", ex.getMessage(), null, false);
				}
				catch (RuntimeException saveEx) {
					log.error("Could not save personal migration failure for user {}. Full message: {}",
							userId, ex.getMessage(), saveEx);
				}
			}
		}
	}

	@Transactional
	public Result migrateInTransaction(Long userId, boolean jsonImportDone, List<PersonalMigrationSkip> skipRows) {
		TableCounts before = tableCounts(userId);
		boolean imported = false;
		TableCounts expected = before;
		if (!jsonImportDone && before.recordTotal() == 0) {
			PersonalDocumentDto json = readJson(userId, skipRows);
			if (json != null) {
				expected = jsonCounts(json);
				UserAccount user = users.findById(userId).orElseThrow();
				personal.replaceFromBackup(user.getUsername(), json);
				imported = true;
			}
		}
		TableCounts after = tableCounts(userId);
		if (!expected.sameRecords(after)) {
			throw new IllegalStateException(
					"Personal counts differ for user " + userId
							+ ": dues " + expected.due + " vs " + after.due
							+ ", taxes " + expected.tax + " vs " + after.tax
							+ ", utilities " + expected.utility + " vs " + after.utility
							+ ", subscriptions " + expected.subscription + " vs " + after.subscription
							+ ", expenses " + expected.expense + " vs " + after.expense
							+ ", purchases " + expected.purchase + " vs " + after.purchase
							+ ", documents " + expected.document + " vs " + after.document
							+ ", rentals " + expected.rental + " vs " + after.rental
							+ ", cards " + expected.card + " vs " + after.card
							+ ", budgets " + expected.budget + " vs " + after.budget
							+ ", reminders " + expected.reminder + " vs " + after.reminder
							+ ", todos " + expected.todo + " vs " + after.todo
							+ ", expense total " + expected.expenseTotal + " vs " + after.expenseTotal
							+ ", purchase total " + expected.purchaseTotal + " vs " + after.purchaseTotal
							+ ", due total " + expected.dueTotal + " vs " + after.dueTotal
							+ ", tax total " + expected.taxTotal + " vs " + after.taxTotal
							+ ", utility total " + expected.utilityTotal + " vs " + after.utilityTotal
							+ ", subscription total " + expected.subscriptionTotal + " vs " + after.subscriptionTotal
							+ ", rent total " + expected.rentTotal + " vs " + after.rentTotal
							+ ", budget total " + expected.budgetTotal + " vs " + after.budgetTotal);
		}
		return new Result(new PersonalMigrationStatusService.Counts(
				before.due, after.due,
				before.tax, after.tax,
				before.utility, after.utility,
				before.subscription, after.subscription,
				before.expense, after.expense,
				before.purchase, after.purchase,
				before.document, after.document,
				before.rental, after.rental,
				before.card, after.card,
				before.budget, after.budget,
				before.reminder, after.reminder,
				before.todo, after.todo,
				before.expenseTotal, after.expenseTotal,
				before.purchaseTotal, after.purchaseTotal,
				before.dueTotal, after.dueTotal,
				before.taxTotal, after.taxTotal,
				before.utilityTotal, after.utilityTotal,
				before.subscriptionTotal, after.subscriptionTotal,
				before.rentTotal, after.rentTotal,
				before.budgetTotal, after.budgetTotal), imported);
	}

	private PersonalDocumentDto readJson(Long userId, List<PersonalMigrationSkip> skipRows) {
		return states.findById(userId).map(state -> {
			try {
				JsonNode root = mapper.readTree(state.getPayload());
				if (root == null || root.isEmpty()) {
					return null;
				}
				PersonalDocumentDto parsed = mapper.treeToValue(root, PersonalDocumentDto.class);
				return filter(parsed, skipRows);
			}
			catch (RuntimeException ex) {
				throw new IllegalStateException("Could not read personal_state for user " + userId, ex);
			}
		}).orElse(null);
	}

	private PersonalDocumentDto filter(PersonalDocumentDto raw, List<PersonalMigrationSkip> skipRows) {
		List<DueDto> dues = new ArrayList<>();
		if (raw.dues() != null) {
			for (DueDto item : raw.dues()) {
				if (item == null || item.title() == null || item.title().isBlank()) {
					skipRows.add(skip("due", item == null || item.id() == null ? "?" : item.id(), "Due is missing a title", String.valueOf(item)));
					continue;
				}
				dues.add(item);
			}
		}
		List<ExpenseDto> expenses = new ArrayList<>();
		if (raw.expenses() != null) {
			for (ExpenseDto item : raw.expenses()) {
				if (item == null || item.date() == null || item.date().isBlank()) {
					skipRows.add(skip("expense", item == null || item.id() == null ? "?" : item.id(), "Expense is missing a date", String.valueOf(item)));
					continue;
				}
				expenses.add(item);
			}
		}
		List<TaxDto> taxes = keep(raw.taxes());
		List<UtilityDto> utilities = keep(raw.utilities());
		List<SubscriptionDto> subscriptions = keep(raw.subscriptions());
		List<PurchaseDto> purchases = keep(raw.purchases());
		List<RentalDto> rentals = keep(raw.rentals());
		List<BudgetDto> budgets = keep(raw.budgets());
		List<ReminderDto> reminders = keep(raw.reminders());
		List<TodoDto> todos = keep(raw.todos());
		return new PersonalDocumentDto(
				dues, taxes, utilities, subscriptions, expenses, purchases, rentals,
				keep(raw.rentPayments()), keep(raw.subRenewalLog()), keep(raw.creditCards()),
				keep(raw.ccPayments()), keep(raw.ccStmtReviews()), keep(raw.documents()),
				budgets, reminders, todos, raw.settings());
	}

	private <T> List<T> keep(List<T> list) {
		return list == null ? List.of() : list.stream().filter(item -> item != null).toList();
	}

	private PersonalMigrationSkip skip(String table, String sourceId, String reason, String raw) {
		PersonalMigrationSkip row = new PersonalMigrationSkip();
		row.setSourceTable(table);
		row.setSourceId(sourceId);
		row.setReason(reason);
		row.setRawData(raw == null ? "" : raw);
		return row;
	}

	private TableCounts tableCounts(Long userId) {
		return new TableCounts(
				count("select count(*) from persona.due where user_id = ?", userId),
				count("select count(*) from persona.tax_payment where user_id = ?", userId),
				count("select count(*) from persona.utility_bill where user_id = ?", userId),
				count("select count(*) from persona.subscription where user_id = ?", userId),
				count("select count(*) from persona.expense where user_id = ?", userId),
				count("select count(*) from persona.purchase where user_id = ?", userId),
				count("select count(*) from persona.document where user_id = ?", userId),
				count("select count(*) from persona.rental where user_id = ?", userId),
				count("select count(*) from persona.credit_card where user_id = ?", userId),
				count("select count(*) from persona.budget where user_id = ?", userId),
				count("select count(*) from persona.reminder where user_id = ?", userId),
				count("select count(*) from persona.todo where user_id = ?", userId),
				sum("select coalesce(sum(amount), 0) from persona.expense where user_id = ?", userId),
				sum("select coalesce(sum(amount), 0) from persona.purchase where user_id = ?", userId),
				sum("select coalesce(sum(amount), 0) from persona.due where user_id = ?", userId),
				sum("select coalesce(sum(amount), 0) from persona.tax_payment where user_id = ?", userId),
				sum("select coalesce(sum(amount), 0) from persona.utility_bill where user_id = ?", userId),
				sum("select coalesce(sum(amount), 0) from persona.subscription where user_id = ?", userId),
				sum("select coalesce(sum(amount), 0) from persona.rent_payment where user_id = ?", userId),
				sum("select coalesce(sum(planned), 0) from persona.budget where user_id = ?", userId));
	}

	private TableCounts jsonCounts(PersonalDocumentDto json) {
		return new TableCounts(
				size(json.dues()),
				size(json.taxes()),
				size(json.utilities()),
				size(json.subscriptions()),
				size(json.expenses()),
				size(json.purchases()),
				size(json.documents()),
				size(json.rentals()),
				size(json.creditCards()),
				size(json.budgets()),
				size(json.reminders()),
				size(json.todos()),
				total(json.expenses() == null ? List.of() : json.expenses().stream().map(ExpenseDto::amount).toList()),
				total(json.purchases() == null ? List.of() : json.purchases().stream().map(PurchaseDto::amount).toList()),
				total(json.dues() == null ? List.of() : json.dues().stream().map(DueDto::amount).toList()),
				total(json.taxes() == null ? List.of() : json.taxes().stream().map(TaxDto::amount).toList()),
				total(json.utilities() == null ? List.of() : json.utilities().stream().map(UtilityDto::amount).toList()),
				total(json.subscriptions() == null ? List.of() : json.subscriptions().stream().map(SubscriptionDto::amount).toList()),
				total(json.rentPayments() == null ? List.of() : json.rentPayments().stream().map(item -> item.amount()).toList()),
				total(json.budgets() == null ? List.of() : json.budgets().stream().map(BudgetDto::planned).toList()));
	}

	private int size(List<?> list) {
		return list == null ? 0 : list.size();
	}

	private BigDecimal total(List<BigDecimal> values) {
		BigDecimal sum = BigDecimal.ZERO;
		for (BigDecimal value : values) {
			sum = sum.add(value == null ? BigDecimal.ZERO : value);
		}
		return sum;
	}

	private int count(String sql, Long userId) {
		Integer value = jdbc.queryForObject(sql, Integer.class, userId);
		return value == null ? 0 : value;
	}

	private BigDecimal sum(String sql, Long userId) {
		BigDecimal value = jdbc.queryForObject(sql, BigDecimal.class, userId);
		return value == null ? BigDecimal.ZERO : value;
	}

	private record TableCounts(
			int due, int tax, int utility, int subscription, int expense, int purchase, int document,
			int rental, int card, int budget, int reminder, int todo,
			BigDecimal expenseTotal, BigDecimal purchaseTotal, BigDecimal dueTotal, BigDecimal taxTotal,
			BigDecimal utilityTotal, BigDecimal subscriptionTotal, BigDecimal rentTotal, BigDecimal budgetTotal) {
		int recordTotal() {
			return due + tax + utility + subscription + expense + purchase + document + rental + card + budget + reminder + todo;
		}

		boolean sameRecords(TableCounts other) {
			return due == other.due && tax == other.tax && utility == other.utility && subscription == other.subscription
					&& expense == other.expense && purchase == other.purchase && document == other.document
					&& rental == other.rental && card == other.card && budget == other.budget
					&& reminder == other.reminder && todo == other.todo
					&& expenseTotal.compareTo(other.expenseTotal) == 0
					&& purchaseTotal.compareTo(other.purchaseTotal) == 0
					&& dueTotal.compareTo(other.dueTotal) == 0
					&& taxTotal.compareTo(other.taxTotal) == 0
					&& utilityTotal.compareTo(other.utilityTotal) == 0
					&& subscriptionTotal.compareTo(other.subscriptionTotal) == 0
					&& rentTotal.compareTo(other.rentTotal) == 0
					&& budgetTotal.compareTo(other.budgetTotal) == 0;
		}
	}

	public record Result(PersonalMigrationStatusService.Counts counts, boolean jsonImported) {
	}
}
