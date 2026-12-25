package com.vickyshub.personal.migration;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "PersonalMigrationRun")
@Table(catalog = "persona", name = "migration_run")
public class PersonalMigrationRun {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false, length = 32)
	private String status;

	@Column(nullable = false)
	private Instant startedAt;

	private Instant finishedAt;

	@Column(nullable = false)
	private int dueCountBefore;
	@Column(nullable = false)
	private int dueCountAfter;
	@Column(nullable = false)
	private int taxCountBefore;
	@Column(nullable = false)
	private int taxCountAfter;
	@Column(nullable = false)
	private int utilityCountBefore;
	@Column(nullable = false)
	private int utilityCountAfter;
	@Column(nullable = false)
	private int subscriptionCountBefore;
	@Column(nullable = false)
	private int subscriptionCountAfter;
	@Column(nullable = false)
	private int expenseCountBefore;
	@Column(nullable = false)
	private int expenseCountAfter;
	@Column(nullable = false)
	private int purchaseCountBefore;
	@Column(nullable = false)
	private int purchaseCountAfter;
	@Column(nullable = false)
	private int documentCountBefore;
	@Column(nullable = false)
	private int documentCountAfter;
	@Column(nullable = false)
	private int rentalCountBefore;
	@Column(nullable = false)
	private int rentalCountAfter;
	@Column(nullable = false)
	private int cardCountBefore;
	@Column(nullable = false)
	private int cardCountAfter;
	@Column(nullable = false)
	private int budgetCountBefore;
	@Column(nullable = false)
	private int budgetCountAfter;
	@Column(nullable = false)
	private int reminderCountBefore;
	@Column(nullable = false)
	private int reminderCountAfter;
	@Column(nullable = false)
	private int todoCountBefore;
	@Column(nullable = false)
	private int todoCountAfter;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal expenseTotalBefore = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal expenseTotalAfter = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal purchaseTotalBefore = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal purchaseTotalAfter = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal dueTotalBefore = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal dueTotalAfter = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal taxTotalBefore = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal taxTotalAfter = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal utilityTotalBefore = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal utilityTotalAfter = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal subscriptionTotalBefore = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal subscriptionTotalAfter = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal rentTotalBefore = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal rentTotalAfter = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal budgetTotalBefore = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal budgetTotalAfter = BigDecimal.ZERO;

	@Column(nullable = false)
	private boolean jsonImportDone;

	@Column(length = 500)
	private String message;

	public Long getId() { return id; }
	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public Instant getStartedAt() { return startedAt; }
	public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
	public Instant getFinishedAt() { return finishedAt; }
	public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }
	public int getDueCountBefore() { return dueCountBefore; }
	public void setDueCountBefore(int dueCountBefore) { this.dueCountBefore = dueCountBefore; }
	public int getDueCountAfter() { return dueCountAfter; }
	public void setDueCountAfter(int dueCountAfter) { this.dueCountAfter = dueCountAfter; }
	public int getTaxCountBefore() { return taxCountBefore; }
	public void setTaxCountBefore(int taxCountBefore) { this.taxCountBefore = taxCountBefore; }
	public int getTaxCountAfter() { return taxCountAfter; }
	public void setTaxCountAfter(int taxCountAfter) { this.taxCountAfter = taxCountAfter; }
	public int getUtilityCountBefore() { return utilityCountBefore; }
	public void setUtilityCountBefore(int utilityCountBefore) { this.utilityCountBefore = utilityCountBefore; }
	public int getUtilityCountAfter() { return utilityCountAfter; }
	public void setUtilityCountAfter(int utilityCountAfter) { this.utilityCountAfter = utilityCountAfter; }
	public int getSubscriptionCountBefore() { return subscriptionCountBefore; }
	public void setSubscriptionCountBefore(int subscriptionCountBefore) { this.subscriptionCountBefore = subscriptionCountBefore; }
	public int getSubscriptionCountAfter() { return subscriptionCountAfter; }
	public void setSubscriptionCountAfter(int subscriptionCountAfter) { this.subscriptionCountAfter = subscriptionCountAfter; }
	public int getExpenseCountBefore() { return expenseCountBefore; }
	public void setExpenseCountBefore(int expenseCountBefore) { this.expenseCountBefore = expenseCountBefore; }
	public int getExpenseCountAfter() { return expenseCountAfter; }
	public void setExpenseCountAfter(int expenseCountAfter) { this.expenseCountAfter = expenseCountAfter; }
	public int getPurchaseCountBefore() { return purchaseCountBefore; }
	public void setPurchaseCountBefore(int purchaseCountBefore) { this.purchaseCountBefore = purchaseCountBefore; }
	public int getPurchaseCountAfter() { return purchaseCountAfter; }
	public void setPurchaseCountAfter(int purchaseCountAfter) { this.purchaseCountAfter = purchaseCountAfter; }
	public int getDocumentCountBefore() { return documentCountBefore; }
	public void setDocumentCountBefore(int documentCountBefore) { this.documentCountBefore = documentCountBefore; }
	public int getDocumentCountAfter() { return documentCountAfter; }
	public void setDocumentCountAfter(int documentCountAfter) { this.documentCountAfter = documentCountAfter; }
	public int getRentalCountBefore() { return rentalCountBefore; }
	public void setRentalCountBefore(int rentalCountBefore) { this.rentalCountBefore = rentalCountBefore; }
	public int getRentalCountAfter() { return rentalCountAfter; }
	public void setRentalCountAfter(int rentalCountAfter) { this.rentalCountAfter = rentalCountAfter; }
	public int getCardCountBefore() { return cardCountBefore; }
	public void setCardCountBefore(int cardCountBefore) { this.cardCountBefore = cardCountBefore; }
	public int getCardCountAfter() { return cardCountAfter; }
	public void setCardCountAfter(int cardCountAfter) { this.cardCountAfter = cardCountAfter; }
	public int getBudgetCountBefore() { return budgetCountBefore; }
	public void setBudgetCountBefore(int budgetCountBefore) { this.budgetCountBefore = budgetCountBefore; }
	public int getBudgetCountAfter() { return budgetCountAfter; }
	public void setBudgetCountAfter(int budgetCountAfter) { this.budgetCountAfter = budgetCountAfter; }
	public int getReminderCountBefore() { return reminderCountBefore; }
	public void setReminderCountBefore(int reminderCountBefore) { this.reminderCountBefore = reminderCountBefore; }
	public int getReminderCountAfter() { return reminderCountAfter; }
	public void setReminderCountAfter(int reminderCountAfter) { this.reminderCountAfter = reminderCountAfter; }
	public int getTodoCountBefore() { return todoCountBefore; }
	public void setTodoCountBefore(int todoCountBefore) { this.todoCountBefore = todoCountBefore; }
	public int getTodoCountAfter() { return todoCountAfter; }
	public void setTodoCountAfter(int todoCountAfter) { this.todoCountAfter = todoCountAfter; }
	public BigDecimal getExpenseTotalBefore() { return expenseTotalBefore; }
	public void setExpenseTotalBefore(BigDecimal expenseTotalBefore) { this.expenseTotalBefore = expenseTotalBefore; }
	public BigDecimal getExpenseTotalAfter() { return expenseTotalAfter; }
	public void setExpenseTotalAfter(BigDecimal expenseTotalAfter) { this.expenseTotalAfter = expenseTotalAfter; }
	public BigDecimal getPurchaseTotalBefore() { return purchaseTotalBefore; }
	public void setPurchaseTotalBefore(BigDecimal purchaseTotalBefore) { this.purchaseTotalBefore = purchaseTotalBefore; }
	public BigDecimal getPurchaseTotalAfter() { return purchaseTotalAfter; }
	public void setPurchaseTotalAfter(BigDecimal purchaseTotalAfter) { this.purchaseTotalAfter = purchaseTotalAfter; }
	public BigDecimal getDueTotalBefore() { return dueTotalBefore; }
	public void setDueTotalBefore(BigDecimal dueTotalBefore) { this.dueTotalBefore = dueTotalBefore; }
	public BigDecimal getDueTotalAfter() { return dueTotalAfter; }
	public void setDueTotalAfter(BigDecimal dueTotalAfter) { this.dueTotalAfter = dueTotalAfter; }
	public BigDecimal getTaxTotalBefore() { return taxTotalBefore; }
	public void setTaxTotalBefore(BigDecimal taxTotalBefore) { this.taxTotalBefore = taxTotalBefore; }
	public BigDecimal getTaxTotalAfter() { return taxTotalAfter; }
	public void setTaxTotalAfter(BigDecimal taxTotalAfter) { this.taxTotalAfter = taxTotalAfter; }
	public BigDecimal getUtilityTotalBefore() { return utilityTotalBefore; }
	public void setUtilityTotalBefore(BigDecimal utilityTotalBefore) { this.utilityTotalBefore = utilityTotalBefore; }
	public BigDecimal getUtilityTotalAfter() { return utilityTotalAfter; }
	public void setUtilityTotalAfter(BigDecimal utilityTotalAfter) { this.utilityTotalAfter = utilityTotalAfter; }
	public BigDecimal getSubscriptionTotalBefore() { return subscriptionTotalBefore; }
	public void setSubscriptionTotalBefore(BigDecimal subscriptionTotalBefore) { this.subscriptionTotalBefore = subscriptionTotalBefore; }
	public BigDecimal getSubscriptionTotalAfter() { return subscriptionTotalAfter; }
	public void setSubscriptionTotalAfter(BigDecimal subscriptionTotalAfter) { this.subscriptionTotalAfter = subscriptionTotalAfter; }
	public BigDecimal getRentTotalBefore() { return rentTotalBefore; }
	public void setRentTotalBefore(BigDecimal rentTotalBefore) { this.rentTotalBefore = rentTotalBefore; }
	public BigDecimal getRentTotalAfter() { return rentTotalAfter; }
	public void setRentTotalAfter(BigDecimal rentTotalAfter) { this.rentTotalAfter = rentTotalAfter; }
	public BigDecimal getBudgetTotalBefore() { return budgetTotalBefore; }
	public void setBudgetTotalBefore(BigDecimal budgetTotalBefore) { this.budgetTotalBefore = budgetTotalBefore; }
	public BigDecimal getBudgetTotalAfter() { return budgetTotalAfter; }
	public void setBudgetTotalAfter(BigDecimal budgetTotalAfter) { this.budgetTotalAfter = budgetTotalAfter; }
	public boolean isJsonImportDone() { return jsonImportDone; }
	public void setJsonImportDone(boolean jsonImportDone) { this.jsonImportDone = jsonImportDone; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
}
