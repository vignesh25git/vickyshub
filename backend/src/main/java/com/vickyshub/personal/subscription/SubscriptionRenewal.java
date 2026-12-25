package com.vickyshub.personal.subscription;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "persona", name = "subscription_renewal")
public class SubscriptionRenewal {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "family_id", nullable = false)
	private Long familyId;

	@Column(name = "subscription_code", length = 64)
	private String subscriptionCode;

	@Column(name = "amount", nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;

	@Column(name = "cycle", length = 20)
	private String cycle;

	@Column(name = "start_date")
	private LocalDate startDate;

	@Column(name = "last_paid")
	private LocalDate lastPaid;

	@Column(name = "next_due")
	private LocalDate nextDue;

	@Column(name = "logged_on")
	private LocalDate loggedOn;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public Long getFamilyId() { return familyId; }
	public void setFamilyId(Long familyId) { this.familyId = familyId; }

	public String getSubscriptionCode() { return subscriptionCode; }
	public void setSubscriptionCode(String subscriptionCode) { this.subscriptionCode = subscriptionCode; }

	public BigDecimal getAmount() { return amount; }
	public void setAmount(BigDecimal amount) { this.amount = amount; }

	public String getCycle() { return cycle; }
	public void setCycle(String cycle) { this.cycle = cycle; }

	public LocalDate getStartDate() { return startDate; }
	public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

	public LocalDate getLastPaid() { return lastPaid; }
	public void setLastPaid(LocalDate lastPaid) { this.lastPaid = lastPaid; }

	public LocalDate getNextDue() { return nextDue; }
	public void setNextDue(LocalDate nextDue) { this.nextDue = nextDue; }

	public LocalDate getLoggedOn() { return loggedOn; }
	public void setLoggedOn(LocalDate loggedOn) { this.loggedOn = loggedOn; }

}
