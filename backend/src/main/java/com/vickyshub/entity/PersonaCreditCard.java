package com.vickyshub.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "persona", name = "credit_card")
public class PersonaCreditCard {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "name", nullable = false, length = 160)
	private String name;

	@Column(name = "billing_start_day", nullable = false)
	private int billingStartDay;

	@Column(name = "billing_end_day", nullable = false)
	private int billingEndDay;

	@Column(name = "statement_day", nullable = false)
	private int statementDay;

	@Column(name = "grace_period_days", nullable = false)
	private int gracePeriodDays;

	@Column(name = "notes", columnDefinition = "TEXT")
	private String notes;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public int getBillingStartDay() { return billingStartDay; }
	public void setBillingStartDay(int billingStartDay) { this.billingStartDay = billingStartDay; }

	public int getBillingEndDay() { return billingEndDay; }
	public void setBillingEndDay(int billingEndDay) { this.billingEndDay = billingEndDay; }

	public int getStatementDay() { return statementDay; }
	public void setStatementDay(int statementDay) { this.statementDay = statementDay; }

	public int getGracePeriodDays() { return gracePeriodDays; }
	public void setGracePeriodDays(int gracePeriodDays) { this.gracePeriodDays = gracePeriodDays; }

	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }

}
