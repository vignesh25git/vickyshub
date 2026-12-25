package com.vickyshub.leave.setting;

import com.vickyshub.leave.note.LeaveNoteRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leave")
public class LeaveSettingController {

	private final LeaveSettingService settings;

	public LeaveSettingController(LeaveSettingService settings) {
		this.settings = settings;
	}

	@GetMapping("/settings")
	public SettingsDto settings(Authentication authentication) {
		return settings.settings(authentication.getName());
	}

	@PutMapping("/settings")
	public SettingsDto saveSettings(Authentication authentication, @RequestBody SettingsDto request) {
		return settings.save(authentication.getName(), request);
	}

	@PutMapping("/notes/{date}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void saveNote(Authentication authentication, @PathVariable String date, @RequestBody LeaveNoteRequest request) {
		settings.saveNote(authentication.getName(), date, request == null ? "" : request.note());
	}
}
