package com.vickyshub.personal.card;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "persona", name = "cc_statement_review")
public class CcStatementReview {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "card_id", nullable = false)
	private Long cardId;

	@Column(name = "period_key", nullable = false, length = 7)
	private String periodKey;

	@Column(name = "reviewed_on")
	private LocalDate reviewedOn;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public Long getCardId() { return cardId; }
	public void setCardId(Long cardId) { this.cardId = cardId; }

	public String getPeriodKey() { return periodKey; }
	public void setPeriodKey(String periodKey) { this.periodKey = periodKey; }

	public LocalDate getReviewedOn() { return reviewedOn; }
	public void setReviewedOn(LocalDate reviewedOn) { this.reviewedOn = reviewedOn; }

}
