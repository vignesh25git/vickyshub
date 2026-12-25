package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaCcStatementReview;

public interface PersonaCcStatementReviewRepository extends JpaRepository<PersonaCcStatementReview, Long> {
	java.util.List<PersonaCcStatementReview> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
}
