package com.vickyshub.personal.migration;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.vickyshub.personal.budget.BudgetDto;
import com.vickyshub.personal.document.PersonalDocumentDto;
import com.vickyshub.personal.due.DueDto;
import com.vickyshub.personal.expense.ExpenseDto;
import com.vickyshub.personal.purchase.PurchaseDto;
import com.vickyshub.personal.subscription.SubscriptionDto;
import com.vickyshub.personal.tax.TaxDto;
import com.vickyshub.personal.utility.UtilityDto;

@Component
public class PersonalMigrationCounts {

	private final JdbcTemplate jdbc;

	public PersonalMigrationCounts(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public TableCounts tableCounts(Long userId) {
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

	public TableCounts jsonCounts(PersonalDocumentDto json) {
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

	public record TableCounts(
			int due, int tax, int utility, int subscription, int expense, int purchase, int document,
			int rental, int card, int budget, int reminder, int todo,
			BigDecimal expenseTotal, BigDecimal purchaseTotal, BigDecimal dueTotal, BigDecimal taxTotal,
			BigDecimal utilityTotal, BigDecimal subscriptionTotal, BigDecimal rentTotal, BigDecimal budgetTotal) {
		public int recordTotal() {
			return due + tax + utility + subscription + expense + purchase + document + rental + card + budget + reminder + todo;
		}

		public boolean sameRecords(TableCounts other) {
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

		public String differMessage(Long userId) {
			return "Personal counts differ for user " + userId;
		}
	}
}
