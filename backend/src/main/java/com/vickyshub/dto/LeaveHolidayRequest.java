package com.vickyshub.dto;

import jakarta.validation.constraints.NotBlank;

public record LeaveHolidayRequest(
		@NotBlank String name,
		@NotBlank String date,
		String type) {
}
