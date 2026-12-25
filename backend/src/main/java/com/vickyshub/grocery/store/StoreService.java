package com.vickyshub.grocery.store;

import org.springframework.stereotype.Service;

import com.vickyshub.grocery.correction.ItemNameMatcher;

@Service
public class StoreService {

	private final StoreRepository stores;
	private final ItemNameMatcher names;

	public StoreService(StoreRepository stores, ItemNameMatcher names) {
		this.stores = stores;
		this.names = names;
	}

	public Store findOrCreate(Long userId, String name) {
		String clean = names.normalizeName(name);
		if (clean.isBlank()) {
			return null;
		}
		return stores.findByUserIdAndNameIgnoreCase(userId, clean).orElseGet(() -> {
			Store store = new Store();
			store.setUserId(userId);
			store.setName(clean);
			return stores.save(store);
		});
	}
}
