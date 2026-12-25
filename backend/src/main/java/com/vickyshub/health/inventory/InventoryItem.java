package com.vickyshub.health.inventory;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "health", name = "inventory")
public class InventoryItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false, length = 64)
	private String code;

	@Column(name = "medicine_name", nullable = false, length = 160)
	private String medicineName;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal qty;

	@Column(name = "min_qty", nullable = false, precision = 12, scale = 2)
	private BigDecimal minQty;

	@Column(length = 20)
	private String unit;

	@Column(name = "purchase_date")
	private LocalDate purchaseDate;

	@Column(name = "expiry_date")
	private LocalDate expiryDate;

	@Column(name = "last_updated")
	private Instant lastUpdated;

	public Long getId() { return id; }
	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }
	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }
	public String getMedicineName() { return medicineName; }
	public void setMedicineName(String medicineName) { this.medicineName = medicineName; }
	public BigDecimal getQty() { return qty; }
	public void setQty(BigDecimal qty) { this.qty = qty; }
	public BigDecimal getMinQty() { return minQty; }
	public void setMinQty(BigDecimal minQty) { this.minQty = minQty; }
	public String getUnit() { return unit; }
	public void setUnit(String unit) { this.unit = unit; }
	public LocalDate getPurchaseDate() { return purchaseDate; }
	public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }
	public LocalDate getExpiryDate() { return expiryDate; }
	public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
	public Instant getLastUpdated() { return lastUpdated; }
	public void setLastUpdated(Instant lastUpdated) { this.lastUpdated = lastUpdated; }
}
