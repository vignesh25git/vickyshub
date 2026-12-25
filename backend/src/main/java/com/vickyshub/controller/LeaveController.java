package com.vickyshub.controller;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.dto.LeaveActualDto;
import com.vickyshub.dto.LeaveActualRequest;
import com.vickyshub.dto.LeaveBackupRequest;
import com.vickyshub.dto.LeaveBalancesDto;
import com.vickyshub.dto.LeaveDashboardDto;
import com.vickyshub.dto.LeaveDocumentDto;
import com.vickyshub.dto.LeaveHolidayDto;
import com.vickyshub.dto.LeaveHolidayImportRequest;
import com.vickyshub.dto.LeaveHolidayRequest;
import com.vickyshub.dto.LeaveNoteRequest;
import com.vickyshub.dto.LeavePlannedDto;
import com.vickyshub.dto.LeavePlannedRequest;
import com.vickyshub.dto.LeaveReportsDto;
import com.vickyshub.dto.LeaveSettingsDto;
import com.vickyshub.dto.LeaveValidationDto;
import com.vickyshub.service.LeaveService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/leave")
public class LeaveController {

	private final LeaveService leave;

	public LeaveController(LeaveService leave) {
		this.leave = leave;
	}

	@GetMapping
	public LeaveDocumentDto document(Authentication authentication) {
		return leave.document(authentication.getName());
	}

	@GetMapping("/dashboard")
	public LeaveDashboardDto dashboard(Authentication authentication) {
		return leave.dashboard(authentication.getName());
	}

	@GetMapping("/balances")
	public LeaveBalancesDto balances(Authentication authentication) {
		return leave.balances(authentication.getName());
	}

	@GetMapping("/planned")
	public List<LeavePlannedDto> planned(Authentication authentication) {
		return leave.planned(authentication.getName());
	}

	@PostMapping("/planned")
	@ResponseStatus(HttpStatus.CREATED)
	public LeavePlannedDto createPlanned(Authentication authentication, @Valid @RequestBody LeavePlannedRequest request) {
		return leave.createPlanned(authentication.getName(), request);
	}

	@PutMapping("/planned/{id}")
	public LeavePlannedDto updatePlanned(
			Authentication authentication,
			@PathVariable Long id,
			@Valid @RequestBody LeavePlannedRequest request) {
		return leave.updatePlanned(authentication.getName(), id, request);
	}

	@DeleteMapping("/planned/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deletePlanned(Authentication authentication, @PathVariable Long id) {
		leave.deletePlanned(authentication.getName(), id);
	}

	@PostMapping("/planned/{id}/taken")
	public LeaveDocumentDto markTaken(Authentication authentication, @PathVariable Long id) {
		return leave.markTaken(authentication.getName(), id);
	}

	@PostMapping("/planned/{id}/not-taken")
	public LeaveDocumentDto markNotTaken(Authentication authentication, @PathVariable Long id) {
		return leave.markNotTaken(authentication.getName(), id);
	}

	@PostMapping("/planned/validate")
	public LeaveValidationDto validatePlanned(
			Authentication authentication,
			@RequestParam(required = false) String id,
			@RequestBody LeavePlannedRequest request) {
		return leave.validatePlanned(authentication.getName(), id, request);
	}

	@GetMapping("/actual")
	public List<LeaveActualDto> actual(Authentication authentication) {
		return leave.actual(authentication.getName());
	}

	@PostMapping("/actual")
	@ResponseStatus(HttpStatus.CREATED)
	public LeaveActualDto createActual(Authentication authentication, @Valid @RequestBody LeaveActualRequest request) {
		return leave.createActual(authentication.getName(), request);
	}

	@PutMapping("/actual/{id}")
	public LeaveActualDto updateActual(
			Authentication authentication,
			@PathVariable Long id,
			@Valid @RequestBody LeaveActualRequest request) {
		return leave.updateActual(authentication.getName(), id, request);
	}

	@DeleteMapping("/actual/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteActual(Authentication authentication, @PathVariable Long id) {
		leave.deleteActual(authentication.getName(), id);
	}

	@PostMapping("/actual/validate")
	public LeaveValidationDto validateActual(
			Authentication authentication,
			@RequestParam(required = false) String id,
			@RequestBody LeaveActualRequest request) {
		return leave.validateActual(authentication.getName(), id, request);
	}

	@GetMapping("/holidays")
	public List<LeaveHolidayDto> holidays(Authentication authentication) {
		return leave.holidays(authentication.getName());
	}

	@PostMapping("/holidays")
	@ResponseStatus(HttpStatus.CREATED)
	public LeaveHolidayDto createHoliday(Authentication authentication, @Valid @RequestBody LeaveHolidayRequest request) {
		return leave.createHoliday(authentication.getName(), request);
	}

	@PutMapping("/holidays/{id}")
	public LeaveHolidayDto updateHoliday(
			Authentication authentication,
			@PathVariable Long id,
			@Valid @RequestBody LeaveHolidayRequest request) {
		return leave.updateHoliday(authentication.getName(), id, request);
	}

	@DeleteMapping("/holidays/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteHoliday(Authentication authentication, @PathVariable Long id) {
		leave.deleteHoliday(authentication.getName(), id);
	}

	@PostMapping("/holidays/import")
	public List<LeaveHolidayDto> importHolidays(Authentication authentication, @RequestBody LeaveHolidayImportRequest request) {
		return leave.importHolidays(authentication.getName(), request);
	}

	@GetMapping("/settings")
	public LeaveSettingsDto settings(Authentication authentication) {
		return leave.settings(authentication.getName());
	}

	@PutMapping("/settings")
	public LeaveSettingsDto saveSettings(Authentication authentication, @RequestBody LeaveSettingsDto request) {
		return leave.saveSettings(authentication.getName(), request);
	}

	@PutMapping("/notes/{date}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void saveNote(Authentication authentication, @PathVariable String date, @RequestBody LeaveNoteRequest request) {
		leave.saveNote(authentication.getName(), date, request == null ? "" : request.note());
	}

	@GetMapping("/reports")
	public LeaveReportsDto reports(Authentication authentication, @RequestParam(required = false) Integer year) {
		return leave.reports(authentication.getName(), year);
	}

	@PostMapping("/backup")
	public LeaveDocumentDto loadBackup(Authentication authentication, @RequestBody LeaveBackupRequest request) {
		return leave.replaceFromBackup(authentication.getName(), request);
	}

	@PostMapping("/reset")
	public LeaveDocumentDto reset(Authentication authentication) {
		return leave.reset(authentication.getName());
	}
}
