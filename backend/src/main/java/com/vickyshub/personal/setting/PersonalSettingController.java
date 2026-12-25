package com.vickyshub.personal.setting;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/personal/settings")
public class PersonalSettingController {

	private final PersonalSettingService settings;

	public PersonalSettingController(PersonalSettingService settings) {
		this.settings = settings;
	}

	@GetMapping
	public SettingsDto view(Authentication authentication) {
		return settings.view(authentication.getName());
	}

	@PutMapping
	public SettingsDto save(Authentication authentication, @RequestBody SettingsDto request) {
		return settings.save(authentication.getName(), request);
	}
}
