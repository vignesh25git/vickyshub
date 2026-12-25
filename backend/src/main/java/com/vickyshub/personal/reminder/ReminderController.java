package com.vickyshub.personal.reminder;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/personal/reminders")
public class ReminderController {

	private final ReminderService reminders;

	public ReminderController(ReminderService reminders) {
		this.reminders = reminders;
	}

	@GetMapping
	public List<ReminderDto> list(Authentication authentication) {
		return reminders.list(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ReminderDto create(Authentication authentication, @RequestBody ReminderDto request) {
		return reminders.create(authentication.getName(), request);
	}

	@PutMapping("/{code}")
	public ReminderDto update(Authentication authentication, @PathVariable String code, @RequestBody ReminderDto request) {
		return reminders.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		reminders.delete(authentication.getName(), code);
	}
}
