package com.vickyshub.grocery.date;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grocery")
public class DateController {

	private final DateService dates;

	public DateController(DateService dates) {
		this.dates = dates;
	}

	@GetMapping("/dates")
	public DateTotalsResponse dates(Authentication authentication) {
		return dates.totals(authentication.getName());
	}

	@GetMapping("/dates/{date}")
	public DateDetailResponse dateDetail(
			Authentication authentication,
			@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return dates.detail(authentication.getName(), date);
	}
}
