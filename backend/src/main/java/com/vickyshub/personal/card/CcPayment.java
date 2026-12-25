package com.vickyshub.personal.card;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "persona", name = "cc_payment")
public class CcPayment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "card_id", nullable = false)
	private Long cardId;

	@Column(name = "period_key", nullable = false, length = 7)
	private String periodKey;

	@Column(name = "paid_on")
	private LocalDate paidOn;

	@Column(name = "no_due", nullable = false)
	private boolean noDue;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public Long getCardId() { return cardId; }
	public void setCardId(Long cardId) { this.cardId = cardId; }

	public String getPeriodKey() { return periodKey; }
	public void setPeriodKey(String periodKey) { this.periodKey = periodKey; }

	public LocalDate getPaidOn() { return paidOn; }
	public void setPaidOn(LocalDate paidOn) { this.paidOn = paidOn; }

	public boolean isNoDue() { return noDue; }
	public void setNoDue(boolean noDue) { this.noDue = noDue; }

}
