package com.vickyshub.grocery.migration;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "grocery", name = "migration_run")
public class MigrationRun {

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
	private int purchaseCountBefore;

	@Column(nullable = false)
	private int purchaseCountAfter;

	@Column(nullable = false)
	private int itemCountBefore;

	@Column(nullable = false)
	private int itemCountAfter;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal totalBefore;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal totalAfter;

	@Column(nullable = false)
	private boolean jsonImportDone;

	@Column(length = 500)
	private String message;

	public Long getId() {
		return id;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Instant getStartedAt() {
		return startedAt;
	}

	public void setStartedAt(Instant startedAt) {
		this.startedAt = startedAt;
	}

	public Instant getFinishedAt() {
		return finishedAt;
	}

	public void setFinishedAt(Instant finishedAt) {
		this.finishedAt = finishedAt;
	}

	public int getPurchaseCountBefore() {
		return purchaseCountBefore;
	}

	public void setPurchaseCountBefore(int purchaseCountBefore) {
		this.purchaseCountBefore = purchaseCountBefore;
	}

	public int getPurchaseCountAfter() {
		return purchaseCountAfter;
	}

	public void setPurchaseCountAfter(int purchaseCountAfter) {
		this.purchaseCountAfter = purchaseCountAfter;
	}

	public int getItemCountBefore() {
		return itemCountBefore;
	}

	public void setItemCountBefore(int itemCountBefore) {
		this.itemCountBefore = itemCountBefore;
	}

	public int getItemCountAfter() {
		return itemCountAfter;
	}

	public void setItemCountAfter(int itemCountAfter) {
		this.itemCountAfter = itemCountAfter;
	}

	public BigDecimal getTotalBefore() {
		return totalBefore;
	}

	public void setTotalBefore(BigDecimal totalBefore) {
		this.totalBefore = totalBefore;
	}

	public BigDecimal getTotalAfter() {
		return totalAfter;
	}

	public void setTotalAfter(BigDecimal totalAfter) {
		this.totalAfter = totalAfter;
	}

	public boolean isJsonImportDone() {
		return jsonImportDone;
	}

	public void setJsonImportDone(boolean jsonImportDone) {
		this.jsonImportDone = jsonImportDone;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
}
