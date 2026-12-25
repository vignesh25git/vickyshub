package com.vickyshub.personal.card;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.card.CreditCard;

public interface CreditCardRepository extends JpaRepository<CreditCard, Long> {
	java.util.List<CreditCard> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
	java.util.Optional<CreditCard> findByUserIdAndCode(Long userId, String code);
}

