package com.vickyshub.tax.advance;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "tax", name = "advance_payment")
public class TaxAdvancePayment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "year_id", nullable = false)
	private Long yearId;

	@Column(name = "due_label", nullable = false, length = 40)
	private String dueLabel;

	@Column(name = "amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;

	@Column(name = "note", length = 240)
	private String note;

	@Column(name = "sort_order", nullable = false)
	private int sortOrder;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public Long getYearId() { return yearId; }
	public void setYearId(Long yearId) { this.yearId = yearId; }

	public String getDueLabel() { return dueLabel; }
	public void setDueLabel(String dueLabel) { this.dueLabel = dueLabel; }

	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }

	public String getNote() { return note; }
	public void setNote(String note) { this.note = note; }

	public int getSortOrder() { return sortOrder; }
	public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

}
