package com.vickyshub.personal.purchase;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.personal.common.PersonalApply;
import com.vickyshub.personal.common.PersonalStore;

@Service
public class PersonalPurchaseService {

	private final PersonalStore store;
	private final PersonalApply apply;

	public PersonalPurchaseService(PersonalStore store, PersonalApply apply) {
		this.store = store;
		this.apply = apply;
	}

	public List<PurchaseDto> list(String username) {
		return store.document(username).purchases();
	}

	@Transactional
	public PurchaseDto create(String username, PurchaseDto dto) {
		Purchase row = new Purchase();
		row.setUserId(store.userId(username));
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.purchase(row, dto);
		return store.mapper().toPurchase(store.purchases.save(row));
	}

	@Transactional
	public PurchaseDto update(String username, String code, PurchaseDto dto) {
		Purchase row = store.purchases.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Purchase"));
		apply.purchase(row, dto);
		return store.mapper().toPurchase(store.purchases.save(row));
	}

	@Transactional
	public void delete(String username, String code) {
		store.purchases.delete(store.purchases.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Purchase")));
	}
}
