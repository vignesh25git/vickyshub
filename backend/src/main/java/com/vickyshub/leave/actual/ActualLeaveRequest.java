package com.vickyshub.leave.actual;

import jakarta.validation.constraints.NotBlank;

public record ActualLeaveRequest(
		@NotBlank String date,
		@NotBlank String type,
		boolean halfDay,
		String reason) {
}
