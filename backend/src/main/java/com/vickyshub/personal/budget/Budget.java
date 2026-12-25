package com.vickyshub.personal.budget;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "persona", name = "budget")
public class Budget {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "month_key", nullable = false, length = 7)
	private String monthKey;

	@Column(name = "category", nullable = false, length = 80)
	private String category;

	@Column(name = "planned", nullable = false, precision = 12, scale = 2)
	private BigDecimal planned;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public String getMonthKey() { return monthKey; }
	public void setMonthKey(String monthKey) { this.monthKey = monthKey; }

	public String getCategory() { return category; }
	public void setCategory(String category) { this.category = category; }

	public BigDecimal getPlanned() { return planned; }
	public void setPlanned(BigDecimal planned) { this.planned = planned; }

}
