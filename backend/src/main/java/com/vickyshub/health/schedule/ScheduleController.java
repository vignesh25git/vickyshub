package com.vickyshub.health.schedule;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.health.document.HealthDocumentDto;

@RestController
@RequestMapping("/api/mothers-health/schedule")
public class ScheduleController {

	private final ScheduleService schedule;

	public ScheduleController(ScheduleService schedule) {
		this.schedule = schedule;
	}

	@GetMapping
	public List<ScheduleDto> list(Authentication authentication) {
		return schedule.list(authentication.getName());
	}

	@GetMapping("/board")
	public HealthScheduleBoardDto board(Authentication authentication, @RequestParam(required = false) String date) {
		return schedule.board(authentication.getName(), date);
	}

	@PostMapping("/toggle")
	public HealthDocumentDto toggle(Authentication authentication, @RequestBody ScheduleToggleRequest request) {
		return schedule.toggle(authentication.getName(), request.date(), request.medId(), request.slot());
	}

	@PostMapping("/as-needed")
	public HealthDocumentDto logAsNeeded(Authentication authentication, @RequestBody ScheduleToggleRequest request) {
		return schedule.logAsNeeded(authentication.getName(), request.date(), request.medId());
	}

	@PostMapping("/as-needed/undo")
	public HealthDocumentDto undoAsNeeded(Authentication authentication, @RequestBody ScheduleToggleRequest request) {
		return schedule.undoAsNeeded(authentication.getName(), request.date(), request.medId());
	}

	@PostMapping("/check-all")
	public HealthScheduleBoardDto checkAll(Authentication authentication, @RequestBody ScheduleToggleRequest request) {
		return schedule.checkAll(authentication.getName(), request.date(), request.slot());
	}

	@PostMapping("/check-all-day")
	public HealthScheduleBoardDto checkAllDay(Authentication authentication, @RequestBody ScheduleToggleRequest request) {
		return schedule.checkAllDay(authentication.getName(), request.date());
	}
}
