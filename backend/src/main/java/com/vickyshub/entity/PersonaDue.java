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
@Table(catalog = "persona", name = "due")
public class PersonaDue {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "title", nullable = false, length = 160)
	private String title;

	@Column(name = "person", length = 120)
	private String person;

	@Column(name = "amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;

	@Column(name = "direction", nullable = false, length = 20)
	private String direction;

	@Column(name = "due_date")
	private LocalDate dueDate;

	@Column(name = "status", nullable = false, length = 20)
	private String status;

	@Column(name = "paid_on")
	private LocalDate paidOn;

	@Column(name = "notes", columnDefinition = "TEXT")
	private String notes;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }

	public String getPerson() { return person; }
	public void setPerson(String person) { this.person = person; }

	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }

	public String getDirection() { return direction; }
	public void setDirection(String direction) { this.direction = direction; }

	public LocalDate getDueDate() { return dueDate; }
	public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }

	public LocalDate getPaidOn() { return paidOn; }
	public void setPaidOn(LocalDate paidOn) { this.paidOn = paidOn; }

	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }

}
