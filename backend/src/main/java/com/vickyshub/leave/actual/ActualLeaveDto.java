package com.vickyshub.leave.actual;


public record ActualLeaveDto(
		String id,
		String date,
		String type,
		boolean halfDay,
		String reason,
		String fromPlanId) {
}
