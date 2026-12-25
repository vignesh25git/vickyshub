package com.vickyshub.leave.holiday;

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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leave/holidays")
public class HolidayController {

	private final HolidayService holidays;

	public HolidayController(HolidayService holidays) {
		this.holidays = holidays;
	}

	@GetMapping
	public List<HolidayDto> list(Authentication authentication) {
		return holidays.list(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public HolidayDto create(Authentication authentication, @Valid @RequestBody HolidayRequest request) {
		return holidays.create(authentication.getName(), request);
	}

	@PutMapping("/{id}")
	public HolidayDto update(
			Authentication authentication,
			@PathVariable Long id,
			@Valid @RequestBody HolidayRequest request) {
		return holidays.update(authentication.getName(), id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable Long id) {
		holidays.delete(authentication.getName(), id);
	}

	@PostMapping("/import")
	public List<HolidayDto> importHolidays(Authentication authentication, @RequestBody HolidayImportRequest request) {
		return holidays.importHolidays(authentication.getName(), request);
	}
}
