package com.vickyshub.tax.setting;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.tax.common.TaxStore;

@Service
public class TaxSettingService {

	private final TaxStore store;

	public TaxSettingService(TaxStore store) {
		this.store = store;
	}

	public TaxSettingsDto settings(String username) {
		return new TaxSettingsDto(store.document(username).fy());
	}

	@Transactional
	public TaxSettingsDto saveSettings(String username, TaxSettingsDto dto) {
		Long userId = store.userId(username);
		TaxSetting setting = store.settings.findById(userId).orElseGet(TaxSetting::new);
		setting.setUserId(userId);
		setting.setCurrentFy(store.or(dto == null ? null : dto.fy(), "2026-27"));
		store.settings.save(setting);
		return settings(username);
	}
}
