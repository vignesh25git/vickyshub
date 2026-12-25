package com.vickyshub.personal.purchase;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "PersonalPurchase")
@Table(catalog = "persona", name = "purchase")
public class Purchase {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "title", nullable = false, length = 160)
	private String title;

	@Column(name = "amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;

	@Column(name = "purchase_date")
	private LocalDate purchaseDate;

	@Column(name = "vendor", length = 120)
	private String vendor;

	@Column(name = "warranty_years", precision = 6, scale = 1)
	private BigDecimal warrantyYears;

	@Column(name = "warranty_until")
	private LocalDate warrantyUntil;

	@Column(name = "return_status", nullable = false, length = 20)
	private String returnStatus;

	@Column(name = "return_date")
	private LocalDate returnDate;

	@Column(name = "refund_amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal refundAmount;

	@Column(name = "refund_date")
	private LocalDate refundDate;

	@Column(name = "notes", columnDefinition = "TEXT")
	private String notes;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }

	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }

	public LocalDate getPurchaseDate() { return purchaseDate; }
	public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }

	public String getVendor() { return vendor; }
	public void setVendor(String vendor) { this.vendor = vendor; }

	public BigDecimal getWarrantyYears() { return warrantyYears; }
	public void setWarrantyYears(BigDecimal warrantyYears) { this.warrantyYears = warrantyYears; }

	public LocalDate getWarrantyUntil() { return warrantyUntil; }
	public void setWarrantyUntil(LocalDate warrantyUntil) { this.warrantyUntil = warrantyUntil; }

	public String getReturnStatus() { return returnStatus; }
	public void setReturnStatus(String returnStatus) { this.returnStatus = returnStatus; }

	public LocalDate getReturnDate() { return returnDate; }
	public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

	public BigDecimal getRefundAmount() { return refundAmount; }
	public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }

	public LocalDate getRefundDate() { return refundDate; }
	public void setRefundDate(LocalDate refundDate) { this.refundDate = refundDate; }

	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }

}
