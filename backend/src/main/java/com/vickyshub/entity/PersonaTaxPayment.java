package com.vickyshub.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "persona", name = "tax_payment")
public class PersonaTaxPayment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "family_id", nullable = false)
	private Long familyId;

	@Column(name = "title", length = 160)
	private String title;

	@Column(name = "tax_type", nullable = false, length = 40)
	private String taxType;

	@Column(name = "account", length = 80)
	private String account;

	@Column(name = "fy_start")
	private Integer fyStart;

	@Column(name = "half", length = 4)
	private String half;

	@Column(name = "period_label", length = 120)
	private String periodLabel;

	@Column(name = "amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;

	@Column(name = "paid_on")
	private LocalDate paidOn;

	@Column(name = "next_due")
	private LocalDate nextDue;

	@Column(name = "notes", columnDefinition = "TEXT")
	private String notes;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public Long getFamilyId() { return familyId; }
	public void setFamilyId(Long familyId) { this.familyId = familyId; }

	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }

	public String getTaxType() { return taxType; }
	public void setTaxType(String taxType) { this.taxType = taxType; }

	public String getAccount() { return account; }
	public void setAccount(String account) { this.account = account; }

	public Integer getFyStart() { return fyStart; }
	public void setFyStart(Integer fyStart) { this.fyStart = fyStart; }

	public String getHalf() { return half; }
	public void setHalf(String half) { this.half = half; }

	public String getPeriodLabel() { return periodLabel; }
	public void setPeriodLabel(String periodLabel) { this.periodLabel = periodLabel; }

	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }

	public LocalDate getPaidOn() { return paidOn; }
	public void setPaidOn(LocalDate paidOn) { this.paidOn = paidOn; }

	public LocalDate getNextDue() { return nextDue; }
	public void setNextDue(LocalDate nextDue) { this.nextDue = nextDue; }

	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }

}
