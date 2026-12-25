package com.vickyshub.leave.dashboard;

import com.vickyshub.leave.document.LeaveDocumentDto;
import java.util.List;

public record LeaveDashboardDto(
		LeaveDocumentDto document,
		LeaveBalancesDto balances,
		LeavePlanningSnapshotDto planning,
		LeaveTakenDto taken,
		List<LeaveForecastPointDto> forecast,
		double yearEndElCarry,
		boolean empty) {
}
