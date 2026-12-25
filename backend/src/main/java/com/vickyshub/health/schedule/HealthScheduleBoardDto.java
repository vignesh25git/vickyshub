package com.vickyshub.health.schedule;

import java.util.List;

public record HealthScheduleBoardDto(
		String date,
		int morningCount,
		int afternoonCount,
		int nightCount,
		int occasionalCount,
		int doneCount,
		int totalCount,
		int completionPct,
		boolean today,
		List<HealthScheduleItemDto> morning,
		List<HealthScheduleItemDto> afternoon,
		List<HealthScheduleItemDto> night,
		List<HealthScheduleItemDto> occasional) {
}
