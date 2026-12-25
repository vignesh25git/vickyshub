package com.vickyshub.leave.common;

import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.actual.ActualLeaveRequest;
import com.vickyshub.leave.backup.LeaveBackupRequest;
import com.vickyshub.leave.dashboard.LeaveBalancesDto;
import com.vickyshub.leave.dashboard.LeaveDashboardDto;
import com.vickyshub.leave.dashboard.LeaveValidationDto;
import com.vickyshub.leave.document.LeaveDocumentDto;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.holiday.HolidayImportRequest;
import com.vickyshub.leave.holiday.HolidayRequest;
import com.vickyshub.leave.note.LeaveNoteRequest;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import com.vickyshub.leave.planned.PlannedLeaveRequest;
import com.vickyshub.leave.report.LeaveReportsDto;
import com.vickyshub.leave.setting.SettingsDto;
import jakarta.validation.Valid;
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
	public List<PlannedLeaveDto> planned(Authentication authentication) {
		return leave.planned(authentication.getName());
	}

	@PostMapping("/planned")
	@ResponseStatus(HttpStatus.CREATED)
	public PlannedLeaveDto createPlanned(Authentication authentication, @Valid @RequestBody PlannedLeaveRequest request) {
		return leave.createPlanned(authentication.getName(), request);
	}

	@PutMapping("/planned/{id}")
	public PlannedLeaveDto updatePlanned(
			Authentication authentication,
			@PathVariable Long id,
			@Valid @RequestBody PlannedLeaveRequest request) {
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
			@RequestBody PlannedLeaveRequest request) {
		return leave.validatePlanned(authentication.getName(), id, request);
	}

	@GetMapping("/actual")
	public List<ActualLeaveDto> actual(Authentication authentication) {
		return leave.actual(authentication.getName());
	}

	@PostMapping("/actual")
	@ResponseStatus(HttpStatus.CREATED)
	public ActualLeaveDto createActual(Authentication authentication, @Valid @RequestBody ActualLeaveRequest request) {
		return leave.createActual(authentication.getName(), request);
	}

	@PutMapping("/actual/{id}")
	public ActualLeaveDto updateActual(
			Authentication authentication,
			@PathVariable Long id,
			@Valid @RequestBody ActualLeaveRequest request) {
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
			@RequestBody ActualLeaveRequest request) {
		return leave.validateActual(authentication.getName(), id, request);
	}

	@GetMapping("/holidays")
	public List<HolidayDto> holidays(Authentication authentication) {
		return leave.holidays(authentication.getName());
	}

	@PostMapping("/holidays")
	@ResponseStatus(HttpStatus.CREATED)
	public HolidayDto createHoliday(Authentication authentication, @Valid @RequestBody HolidayRequest request) {
		return leave.createHoliday(authentication.getName(), request);
	}

	@PutMapping("/holidays/{id}")
	public HolidayDto updateHoliday(
			Authentication authentication,
			@PathVariable Long id,
			@Valid @RequestBody HolidayRequest request) {
		return leave.updateHoliday(authentication.getName(), id, request);
	}

	@DeleteMapping("/holidays/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteHoliday(Authentication authentication, @PathVariable Long id) {
		leave.deleteHoliday(authentication.getName(), id);
	}

	@PostMapping("/holidays/import")
	public List<HolidayDto> importHolidays(Authentication authentication, @RequestBody HolidayImportRequest request) {
		return leave.importHolidays(authentication.getName(), request);
	}

	@GetMapping("/settings")
	public SettingsDto settings(Authentication authentication) {
		return leave.settings(authentication.getName());
	}

	@PutMapping("/settings")
	public SettingsDto saveSettings(Authentication authentication, @RequestBody SettingsDto request) {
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

	@GetMapping("/export")
	public LeaveDocumentDto export(Authentication authentication) {
		return leave.document(authentication.getName());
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
