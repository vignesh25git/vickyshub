package com.vickyshub.leave.dashboard;

import java.util.List;

public record LeaveValidationDto(
		boolean ok,
		List<String> errors,
		List<String> warnings,
		LeaveRangeAnalysisDto analysis,
		Double before,
		Double after,
		Double cost) {
}
