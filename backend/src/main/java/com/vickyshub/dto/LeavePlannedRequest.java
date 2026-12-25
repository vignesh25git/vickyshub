package com.vickyshub.dto;

import jakarta.validation.constraints.NotBlank;

public record LeavePlannedRequest(
		@NotBlank String startDate,
		@NotBlank String endDate,
		@NotBlank String type,
		String status,
		boolean halfDay,
		String reason) {
}
