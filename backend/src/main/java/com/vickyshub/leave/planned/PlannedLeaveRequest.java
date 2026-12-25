package com.vickyshub.leave.planned;

import jakarta.validation.constraints.NotBlank;

public record PlannedLeaveRequest(
		@NotBlank String startDate,
		@NotBlank String endDate,
		@NotBlank String type,
		String status,
		boolean halfDay,
		String reason) {
}
