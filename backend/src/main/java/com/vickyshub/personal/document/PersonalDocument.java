package com.vickyshub.personal.document;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "persona", name = "document")
public class PersonalDocument {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "doc_type", nullable = false, length = 40)
	private String docType;

	@Column(name = "name", nullable = false, length = 160)
	private String name;

	@Column(name = "number", length = 80)
	private String number;

	@Column(name = "provider", length = 120)
	private String provider;

	@Column(name = "amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;

	@Column(name = "issue_date")
	private LocalDate issueDate;

	@Column(name = "expiry_date")
	private LocalDate expiryDate;

	@Column(name = "notes", columnDefinition = "TEXT")
	private String notes;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public String getDocType() { return docType; }
	public void setDocType(String docType) { this.docType = docType; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public String getNumber() { return number; }
	public void setNumber(String number) { this.number = number; }

	public String getProvider() { return provider; }
	public void setProvider(String provider) { this.provider = provider; }

	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }

	public LocalDate getIssueDate() { return issueDate; }
	public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }

	public LocalDate getExpiryDate() { return expiryDate; }
	public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }

}
