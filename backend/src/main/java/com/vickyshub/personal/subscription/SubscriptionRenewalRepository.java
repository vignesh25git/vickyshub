package com.vickyshub.personal.subscription;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.subscription.SubscriptionRenewal;

public interface SubscriptionRenewalRepository extends JpaRepository<SubscriptionRenewal, Long> {
	java.util.List<SubscriptionRenewal> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	java.util.Optional<SubscriptionRenewal> findByUserIdAndCode(Long userId, String code);
}

