package com.vickyshub.dto;

import java.util.List;
import java.util.Map;

public record LeaveDocumentDto(
		LeaveSettingsDto settings,
		List<LeaveHolidayDto> holidays,
		List<LeavePlannedDto> plannedLeaves,
		List<LeaveActualDto> actualLeaves,
		Map<String, String> dayNotes,
		boolean empty) {
}
