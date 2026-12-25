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
@Table(catalog = "persona", name = "rent_payment")
public class RentPayment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "rental_id", nullable = false)
	private Long rentalId;

	@Column(name = "month_key", nullable = false, length = 7)
	private String monthKey;

	@Column(name = "amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;

	@Column(name = "paid_on")
	private LocalDate paidOn;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public Long getRentalId() { return rentalId; }
	public void setRentalId(Long rentalId) { this.rentalId = rentalId; }

	public String getMonthKey() { return monthKey; }
	public void setMonthKey(String monthKey) { this.monthKey = monthKey; }

	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }

	public LocalDate getPaidOn() { return paidOn; }
	public void setPaidOn(LocalDate paidOn) { this.paidOn = paidOn; }

}
