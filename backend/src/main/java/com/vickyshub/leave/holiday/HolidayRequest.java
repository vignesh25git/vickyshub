package com.vickyshub.leave.holiday;

import jakarta.validation.constraints.NotBlank;

public record HolidayRequest(
		@NotBlank String name,
		@NotBlank String date,
		String type) {
}
