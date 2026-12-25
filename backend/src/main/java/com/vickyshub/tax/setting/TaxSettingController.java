package com.vickyshub.tax.setting;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tax/settings")
public class TaxSettingController {

	private final TaxSettingService settings;

	public TaxSettingController(TaxSettingService settings) {
		this.settings = settings;
	}

	@GetMapping
	public TaxSettingsDto settings(Authentication authentication) {
		return settings.settings(authentication.getName());
	}

	@PutMapping
	public TaxSettingsDto save(Authentication authentication, @RequestBody TaxSettingsDto body) {
		return settings.saveSettings(authentication.getName(), body);
	}
}
