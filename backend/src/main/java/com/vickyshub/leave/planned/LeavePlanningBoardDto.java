package com.vickyshub.leave.planned;

import com.vickyshub.leave.dashboard.LeavePlanningSnapshotDto;
import java.util.List;

public record LeavePlanningBoardDto(
		LeavePlanningSnapshotDto snapshot,
		List<Row> rows,
		int count,
		double working,
		double CL,
		double EL,
		double SL) {

	public record Row(
			PlannedLeaveDto plan,
			double total,
			double working,
			int holidayOverlap,
			int weekendOverlap,
			String balance,
			boolean canTake,
			boolean canUntake) {
	}
}
