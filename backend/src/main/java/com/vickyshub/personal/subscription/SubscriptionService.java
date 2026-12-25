package com.vickyshub.personal.subscription;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.personal.common.PersonalApply;
import com.vickyshub.personal.common.PersonalStore;

@Service
public class SubscriptionService {

	private final PersonalStore store;
	private final PersonalApply apply;

	public SubscriptionService(PersonalStore store, PersonalApply apply) {
		this.store = store;
		this.apply = apply;
	}

	public List<SubscriptionDto> list(String username) {
		return store.document(username).subscriptions();
	}

	@Transactional
	public SubscriptionDto create(String username, SubscriptionDto dto) {
		Long userId = store.userId(username);
		Subscription row = new Subscription();
		row.setUserId(userId);
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.subscription(row, dto, userId);
		Subscription saved = store.subscriptions.save(row);
		return store.mapper().toSubscription(saved, store.subFamilyCode(saved.getFamilyId(), saved.getCode()));
	}

	@Transactional
	public SubscriptionDto update(String username, String code, SubscriptionDto dto) {
		Long userId = store.userId(username);
		Subscription row = store.subscriptions.findByUserIdAndCode(userId, code).orElseThrow(() -> store.missing("Subscription"));
		apply.subscription(row, dto, userId);
		Subscription saved = store.subscriptions.save(row);
		return store.mapper().toSubscription(saved, store.subFamilyCode(saved.getFamilyId(), saved.getCode()));
	}

	@Transactional
	public void delete(String username, String code) {
		Long userId = store.userId(username);
		Subscription row = store.subscriptions.findByUserIdAndCode(userId, code).orElseThrow(() -> store.missing("Subscription"));
		Long familyId = row.getFamilyId();
		store.subscriptions.delete(row);
		store.entityManager().flush();
		boolean used = store.subscriptions.findByUserIdOrderByIdDesc(userId).stream().anyMatch(item -> familyId.equals(item.getFamilyId()))
				|| store.subscriptionRenewals.findByUserIdOrderByIdDesc(userId).stream().anyMatch(item -> familyId.equals(item.getFamilyId()));
		if (!used) {
			store.subscriptionFamilies.findById(familyId).ifPresent(store.subscriptionFamilies::delete);
		}
	}

	@Transactional
	public SubscriptionRenewalDto createRenewal(String username, SubscriptionRenewalDto dto) {
		Long userId = store.userId(username);
		SubscriptionRenewal row = new SubscriptionRenewal();
		row.setUserId(userId);
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.renewal(row, dto, userId);
		SubscriptionRenewal saved = store.subscriptionRenewals.save(row);
		return store.mapper().toRenewal(saved, store.subFamilyCode(saved.getFamilyId(), ""));
	}

	@Transactional
	public SubscriptionRenewalDto updateRenewal(String username, String code, SubscriptionRenewalDto dto) {
		Long userId = store.userId(username);
		SubscriptionRenewal row = store.subscriptionRenewals.findByUserIdAndCode(userId, code)
				.orElseThrow(() -> store.missing("Subscription renewal"));
		apply.renewal(row, dto, userId);
		SubscriptionRenewal saved = store.subscriptionRenewals.save(row);
		return store.mapper().toRenewal(saved, store.subFamilyCode(saved.getFamilyId(), ""));
	}

	@Transactional
	public void deleteRenewal(String username, String code) {
		store.subscriptionRenewals.delete(store.subscriptionRenewals.findByUserIdAndCode(store.userId(username), code)
				.orElseThrow(() -> store.missing("Subscription renewal")));
	}
}
