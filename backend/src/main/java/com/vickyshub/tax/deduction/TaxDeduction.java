package com.vickyshub.tax.deduction;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "tax", name = "deduction")
public class TaxDeduction {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "year_id", nullable = false)
	private Long yearId;

	@Column(name = "section", nullable = false, length = 8)
	private String section;

	@Column(name = "item_key", nullable = false, length = 32)
	private String itemKey;

	@Column(name = "amount_a", nullable = false, precision = 12, scale = 2)
	private BigDecimal amountA;

	@Column(name = "amount_d", nullable = false, precision = 12, scale = 2)
	private BigDecimal amountD;

	@Column(name = "amount_pe", nullable = false, precision = 12, scale = 2)
	private BigDecimal amountPe;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public Long getYearId() { return yearId; }
	public void setYearId(Long yearId) { this.yearId = yearId; }

	public String getSection() { return section; }
	public void setSection(String section) { this.section = section; }

	public String getItemKey() { return itemKey; }
	public void setItemKey(String itemKey) { this.itemKey = itemKey; }

	public BigDecimal getAmountA() { return amountA; }
	public void setAmountA(BigDecimal amountA) { this.amountA = amountA; }

	public BigDecimal getAmountD() { return amountD; }
	public void setAmountD(BigDecimal amountD) { this.amountD = amountD; }

	public BigDecimal getAmountPe() { return amountPe; }
	public void setAmountPe(BigDecimal amountPe) { this.amountPe = amountPe; }

}
