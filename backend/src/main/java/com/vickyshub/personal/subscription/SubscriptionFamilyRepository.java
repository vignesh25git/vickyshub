package com.vickyshub.personal.subscription;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.subscription.SubscriptionFamily;

public interface SubscriptionFamilyRepository extends JpaRepository<SubscriptionFamily, Long> {
	java.util.List<SubscriptionFamily> findByUserIdOrderByIdAsc(Long userId);
	void deleteByUserId(Long userId);
	java.util.Optional<SubscriptionFamily> findByUserIdAndCode(Long userId, String code);
}

