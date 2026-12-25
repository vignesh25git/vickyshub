package com.vickyshub.dto;

import jakarta.validation.constraints.NotBlank;

public record LeaveActualRequest(
		@NotBlank String date,
		@NotBlank String type,
		boolean halfDay,
		String reason) {
}
