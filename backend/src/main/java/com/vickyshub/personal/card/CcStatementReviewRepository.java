package com.vickyshub.personal.card;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.card.CcStatementReview;

public interface CcStatementReviewRepository extends JpaRepository<CcStatementReview, Long> {
	java.util.List<CcStatementReview> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	java.util.Optional<CcStatementReview> findByUserIdAndCardIdAndPeriodKey(Long userId, Long cardId, String periodKey);
}

