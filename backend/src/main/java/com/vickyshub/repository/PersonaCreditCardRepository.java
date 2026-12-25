package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaCreditCard;

public interface PersonaCreditCardRepository extends JpaRepository<PersonaCreditCard, Long> {
	java.util.List<PersonaCreditCard> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
