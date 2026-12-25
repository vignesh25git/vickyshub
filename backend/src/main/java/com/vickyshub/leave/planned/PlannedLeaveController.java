package com.vickyshub.leave.planned;

import com.vickyshub.leave.dashboard.LeaveValidationDto;
import com.vickyshub.leave.document.LeaveDocumentDto;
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
@RequestMapping("/api/leave/planned")
public class PlannedLeaveController {

	private final PlannedLeaveService planned;

	public PlannedLeaveController(PlannedLeaveService planned) {
		this.planned = planned;
	}

	@GetMapping
	public List<PlannedLeaveDto> list(Authentication authentication) {
		return planned.list(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PlannedLeaveDto create(Authentication authentication, @Valid @RequestBody PlannedLeaveRequest request) {
		return planned.create(authentication.getName(), request);
	}

	@PutMapping("/{id}")
	public PlannedLeaveDto update(
			Authentication authentication,
			@PathVariable Long id,
			@Valid @RequestBody PlannedLeaveRequest request) {
		return planned.update(authentication.getName(), id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable Long id) {
		planned.delete(authentication.getName(), id);
	}

	@PostMapping("/{id}/taken")
	public LeaveDocumentDto markTaken(Authentication authentication, @PathVariable Long id) {
		return planned.markTaken(authentication.getName(), id);
	}

	@PostMapping("/{id}/not-taken")
	public LeaveDocumentDto markNotTaken(Authentication authentication, @PathVariable Long id) {
		return planned.markNotTaken(authentication.getName(), id);
	}

	@PostMapping("/validate")
	public LeaveValidationDto validate(
			Authentication authentication,
			@RequestParam(required = false) String id,
			@RequestBody PlannedLeaveRequest request) {
		return planned.validate(authentication.getName(), id, request);
	}
}
