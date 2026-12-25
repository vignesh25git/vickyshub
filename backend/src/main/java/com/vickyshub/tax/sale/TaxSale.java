package com.vickyshub.tax.sale;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "tax", name = "sale")
public class TaxSale {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "year_id", nullable = false)
	private Long yearId;

	@Column(name = "lot_code", length = 64)
	private String lotCode;

	@Column(name = "buy_date")
	private LocalDate buyDate;

	@Column(name = "sale_date")
	private LocalDate saleDate;

	@Column(name = "name", length = 160)
	private String name;

	@Column(name = "qty", nullable = false, precision = 16, scale = 4)
	private BigDecimal qty;

	@Column(name = "sale_amount", nullable = false, precision = 16, scale = 4)
	private BigDecimal saleAmount;

	@Column(name = "cost", nullable = false, precision = 16, scale = 4)
	private BigDecimal cost;

	@Column(name = "kind", length = 16)
	private String kind;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public Long getYearId() { return yearId; }
	public void setYearId(Long yearId) { this.yearId = yearId; }

	public String getLotCode() { return lotCode; }
	public void setLotCode(String lotCode) { this.lotCode = lotCode; }

	public LocalDate getBuyDate() { return buyDate; }
	public void setBuyDate(LocalDate buyDate) { this.buyDate = buyDate; }

	public LocalDate getSaleDate() { return saleDate; }
	public void setSaleDate(LocalDate saleDate) { this.saleDate = saleDate; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public BigDecimal getQty() { return qty; }
	public void setQty(BigDecimal qty) { this.qty = qty; }

	public BigDecimal getSaleAmount() { return saleAmount; }
	public void setSaleAmount(BigDecimal saleAmount) { this.saleAmount = saleAmount; }

	public BigDecimal getCost() { return cost; }
	public void setCost(BigDecimal cost) { this.cost = cost; }

	public String getKind() { return kind; }
	public void setKind(String kind) { this.kind = kind; }

}
