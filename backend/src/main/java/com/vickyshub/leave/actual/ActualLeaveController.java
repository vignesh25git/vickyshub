package com.vickyshub.leave.actual;

import com.vickyshub.leave.dashboard.LeaveValidationDto;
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
@RequestMapping("/api/leave/actual")
public class ActualLeaveController {

	private final ActualLeaveService actuals;

	public ActualLeaveController(ActualLeaveService actuals) {
		this.actuals = actuals;
	}

	@GetMapping
	public List<ActualLeaveDto> list(Authentication authentication) {
		return actuals.list(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ActualLeaveDto create(Authentication authentication, @Valid @RequestBody ActualLeaveRequest request) {
		return actuals.create(authentication.getName(), request);
	}

	@PutMapping("/{id}")
	public ActualLeaveDto update(
			Authentication authentication,
			@PathVariable Long id,
			@Valid @RequestBody ActualLeaveRequest request) {
		return actuals.update(authentication.getName(), id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable Long id) {
		actuals.delete(authentication.getName(), id);
	}

	@PostMapping("/validate")
	public LeaveValidationDto validate(
			Authentication authentication,
			@RequestParam(required = false) String id,
			@RequestBody ActualLeaveRequest request) {
		return actuals.validate(authentication.getName(), id, request);
	}
}
