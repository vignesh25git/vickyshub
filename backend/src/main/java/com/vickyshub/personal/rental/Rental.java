package com.vickyshub.personal.rental;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "persona", name = "rental")
public class Rental {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "title", nullable = false, length = 160)
	private String title;

	@Column(name = "tenant", length = 120)
	private String tenant;

	@Column(name = "phone", length = 40)
	private String phone;

	@Column(name = "rent_amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal rentAmount;

	@Column(name = "amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;

	@Column(name = "rent_timing", nullable = false, length = 20)
	private String rentTiming;

	@Column(name = "due_day", nullable = false)
	private int dueDay;

	@Column(name = "agreement_start")
	private LocalDate agreementStart;

	@Column(name = "agreement_months")
	private Integer agreementMonths;

	@Column(name = "agreement_end")
	private LocalDate agreementEnd;

	@Column(name = "status", nullable = false, length = 20)
	private String status;

	@Column(name = "notes", columnDefinition = "TEXT")
	private String notes;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }

	public String getTenant() { return tenant; }
	public void setTenant(String tenant) { this.tenant = tenant; }

	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }

	public BigDecimal getRentAmount() { return rentAmount; }
	public void setRentAmount(BigDecimal rentAmount) { this.rentAmount = rentAmount; }

	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }

	public String getRentTiming() { return rentTiming; }
	public void setRentTiming(String rentTiming) { this.rentTiming = rentTiming; }

	public int getDueDay() { return dueDay; }
	public void setDueDay(int dueDay) { this.dueDay = dueDay; }

	public LocalDate getAgreementStart() { return agreementStart; }
	public void setAgreementStart(LocalDate agreementStart) { this.agreementStart = agreementStart; }

	public Integer getAgreementMonths() { return agreementMonths; }
	public void setAgreementMonths(Integer agreementMonths) { this.agreementMonths = agreementMonths; }

	public LocalDate getAgreementEnd() { return agreementEnd; }
	public void setAgreementEnd(LocalDate agreementEnd) { this.agreementEnd = agreementEnd; }

	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }

	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }

}
