package com.vickyshub.tax.definition;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "tax", name = "definition")
public class TaxDefinition {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "year_id", nullable = false)
	private Long yearId;

	@Column(name = "component", nullable = false, length = 32)
	private String component;

	@Column(name = "monthly", nullable = false, precision = 12, scale = 2)
	private BigDecimal monthly;

	@Column(name = "annual", nullable = false, precision = 12, scale = 2)
	private BigDecimal annual;

	@Column(name = "comment", length = 400)
	private String comment;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public Long getYearId() { return yearId; }
	public void setYearId(Long yearId) { this.yearId = yearId; }

	public String getComponent() { return component; }
	public void setComponent(String component) { this.component = component; }

	public BigDecimal getMonthly() { return monthly; }
	public void setMonthly(BigDecimal monthly) { this.monthly = monthly; }

	public BigDecimal getAnnual() { return annual; }
	public void setAnnual(BigDecimal annual) { this.annual = annual; }

	public String getComment() { return comment; }
	public void setComment(String comment) { this.comment = comment; }

}
