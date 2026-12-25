package com.vickyshub.personal.expense;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "persona", name = "expense")
public class Expense {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "title", nullable = false, length = 160)
	private String title;

	@Column(name = "amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;

	@Column(name = "expense_date", nullable = false)
	private LocalDate expenseDate;

	@Column(name = "category", length = 80)
	private String category;

	@Column(name = "subcategory", length = 80)
	private String subcategory;

	@Column(name = "payment_mode", length = 80)
	private String paymentMode;

	@Column(name = "notes", columnDefinition = "TEXT")
	private String notes;

	@Column(name = "source_id", length = 120)
	private String sourceId;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }

	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }

	public LocalDate getExpenseDate() { return expenseDate; }
	public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }

	public String getCategory() { return category; }
	public void setCategory(String category) { this.category = category; }

	public String getSubcategory() { return subcategory; }
	public void setSubcategory(String subcategory) { this.subcategory = subcategory; }

	public String getPaymentMode() { return paymentMode; }
	public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }

	public String getSourceId() { return sourceId; }
	public void setSourceId(String sourceId) { this.sourceId = sourceId; }

}
