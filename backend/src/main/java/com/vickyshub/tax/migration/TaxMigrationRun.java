package com.vickyshub.tax.migration;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "TaxMigrationRun")
@Table(catalog = "tax", name = "migration_run")
public class TaxMigrationRun {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false, length = 32)
	private String status;

	@Column(nullable = false)
	private Instant startedAt;

	private Instant finishedAt;

	@Column(nullable = false)
	private int yearCountBefore;
	@Column(nullable = false)
	private int yearCountAfter;
	@Column(nullable = false)
	private int monthCountBefore;
	@Column(nullable = false)
	private int monthCountAfter;
	@Column(nullable = false)
	private int holdingCountBefore;
	@Column(nullable = false)
	private int holdingCountAfter;
	@Column(nullable = false)
	private int saleCountBefore;
	@Column(nullable = false)
	private int saleCountAfter;
	@Column(nullable = false)
	private int propertyCountBefore;
	@Column(nullable = false)
	private int propertyCountAfter;

	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal earnTotalBefore = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal earnTotalAfter = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal rentTotalBefore = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal rentTotalAfter = BigDecimal.ZERO;
	@Column(nullable = false, precision = 16, scale = 4)
	private BigDecimal saleTotalBefore = BigDecimal.ZERO;
	@Column(nullable = false, precision = 16, scale = 4)
	private BigDecimal saleTotalAfter = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal otherTotalBefore = BigDecimal.ZERO;
	@Column(nullable = false, precision = 14, scale = 2)
	private BigDecimal otherTotalAfter = BigDecimal.ZERO;

	@Column(nullable = false)
	private boolean jsonImportDone;

	@Column(length = 500)
	private String message;

	public Long getId() { return id; }
	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public Instant getStartedAt() { return startedAt; }
	public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
	public Instant getFinishedAt() { return finishedAt; }
	public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }
	public int getYearCountBefore() { return yearCountBefore; }
	public void setYearCountBefore(int yearCountBefore) { this.yearCountBefore = yearCountBefore; }
	public int getYearCountAfter() { return yearCountAfter; }
	public void setYearCountAfter(int yearCountAfter) { this.yearCountAfter = yearCountAfter; }
	public int getMonthCountBefore() { return monthCountBefore; }
	public void setMonthCountBefore(int monthCountBefore) { this.monthCountBefore = monthCountBefore; }
	public int getMonthCountAfter() { return monthCountAfter; }
	public void setMonthCountAfter(int monthCountAfter) { this.monthCountAfter = monthCountAfter; }
	public int getHoldingCountBefore() { return holdingCountBefore; }
	public void setHoldingCountBefore(int holdingCountBefore) { this.holdingCountBefore = holdingCountBefore; }
	public int getHoldingCountAfter() { return holdingCountAfter; }
	public void setHoldingCountAfter(int holdingCountAfter) { this.holdingCountAfter = holdingCountAfter; }
	public int getSaleCountBefore() { return saleCountBefore; }
	public void setSaleCountBefore(int saleCountBefore) { this.saleCountBefore = saleCountBefore; }
	public int getSaleCountAfter() { return saleCountAfter; }
	public void setSaleCountAfter(int saleCountAfter) { this.saleCountAfter = saleCountAfter; }
	public int getPropertyCountBefore() { return propertyCountBefore; }
	public void setPropertyCountBefore(int propertyCountBefore) { this.propertyCountBefore = propertyCountBefore; }
	public int getPropertyCountAfter() { return propertyCountAfter; }
	public void setPropertyCountAfter(int propertyCountAfter) { this.propertyCountAfter = propertyCountAfter; }
	public BigDecimal getEarnTotalBefore() { return earnTotalBefore; }
	public void setEarnTotalBefore(BigDecimal earnTotalBefore) { this.earnTotalBefore = earnTotalBefore; }
	public BigDecimal getEarnTotalAfter() { return earnTotalAfter; }
	public void setEarnTotalAfter(BigDecimal earnTotalAfter) { this.earnTotalAfter = earnTotalAfter; }
	public BigDecimal getRentTotalBefore() { return rentTotalBefore; }
	public void setRentTotalBefore(BigDecimal rentTotalBefore) { this.rentTotalBefore = rentTotalBefore; }
	public BigDecimal getRentTotalAfter() { return rentTotalAfter; }
	public void setRentTotalAfter(BigDecimal rentTotalAfter) { this.rentTotalAfter = rentTotalAfter; }
	public BigDecimal getSaleTotalBefore() { return saleTotalBefore; }
	public void setSaleTotalBefore(BigDecimal saleTotalBefore) { this.saleTotalBefore = saleTotalBefore; }
	public BigDecimal getSaleTotalAfter() { return saleTotalAfter; }
	public void setSaleTotalAfter(BigDecimal saleTotalAfter) { this.saleTotalAfter = saleTotalAfter; }
	public BigDecimal getOtherTotalBefore() { return otherTotalBefore; }
	public void setOtherTotalBefore(BigDecimal otherTotalBefore) { this.otherTotalBefore = otherTotalBefore; }
	public BigDecimal getOtherTotalAfter() { return otherTotalAfter; }
	public void setOtherTotalAfter(BigDecimal otherTotalAfter) { this.otherTotalAfter = otherTotalAfter; }
	public boolean isJsonImportDone() { return jsonImportDone; }
	public void setJsonImportDone(boolean jsonImportDone) { this.jsonImportDone = jsonImportDone; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
}
