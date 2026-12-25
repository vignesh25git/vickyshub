package com.vickyshub.personal.setting;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.personal.common.PersonalSeed;
import com.vickyshub.personal.common.PersonalStore;

@Service
public class PersonalSettingService {

	private final PersonalStore store;
	private final PersonalSeed seed;

	public PersonalSettingService(PersonalStore store, PersonalSeed seed) {
		this.store = store;
		this.seed = seed;
	}

	public SettingsDto view(String username) {
		return store.document(username).settings();
	}

	@Transactional
	public SettingsDto save(String username, SettingsDto dto) {
		Long userId = store.userId(username);
		store.subcategories.deleteByUserId(userId);
		store.categories.deleteByUserId(userId);
		store.paymentModes.deleteByUserId(userId);
		store.settings.deleteByUserId(userId);
		store.entityManager().flush();
		seed.seedDefaults(userId, dto);
		return view(username);
	}
}
