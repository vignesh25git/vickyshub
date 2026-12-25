package com.vickyshub.personal.subscription;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.subscription.Subscription;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
	java.util.List<Subscription> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
	java.util.Optional<Subscription> findByUserIdAndCode(Long userId, String code);
}

