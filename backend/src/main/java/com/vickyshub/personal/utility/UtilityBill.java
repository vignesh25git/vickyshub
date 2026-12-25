package com.vickyshub.personal.utility;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "persona", name = "utility_bill")
public class UtilityBill {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "family_id", nullable = false)
	private Long familyId;

	@Column(name = "name", nullable = false, length = 160)
	private String name;

	@Column(name = "utility_type", length = 40)
	private String utilityType;

	@Column(name = "account", length = 80)
	private String account;

	@Column(name = "amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;

	@Column(name = "cycle", length = 20)
	private String cycle;

	@Column(name = "validity_days", nullable = false)
	private int validityDays;

	@Column(name = "start_date")
	private LocalDate startDate;

	@Column(name = "last_paid")
	private LocalDate lastPaid;

	@Column(name = "next_due")
	private LocalDate nextDue;

	@Column(name = "status", nullable = false, length = 20)
	private String status;

	@Column(name = "notes", columnDefinition = "TEXT")
	private String notes;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public Long getFamilyId() { return familyId; }
	public void setFamilyId(Long familyId) { this.familyId = familyId; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public String getUtilityType() { return utilityType; }
	public void setUtilityType(String utilityType) { this.utilityType = utilityType; }

	public String getAccount() { return account; }
	public void setAccount(String account) { this.account = account; }

	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }

	public String getCycle() { return cycle; }
	public void setCycle(String cycle) { this.cycle = cycle; }

	public int getValidityDays() { return validityDays; }
	public void setValidityDays(int validityDays) { this.validityDays = validityDays; }

	public LocalDate getStartDate() { return startDate; }
	public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

	public LocalDate getLastPaid() { return lastPaid; }
	public void setLastPaid(LocalDate lastPaid) { this.lastPaid = lastPaid; }

	public LocalDate getNextDue() { return nextDue; }
	public void setNextDue(LocalDate nextDue) { this.nextDue = nextDue; }

	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }

	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }

}
