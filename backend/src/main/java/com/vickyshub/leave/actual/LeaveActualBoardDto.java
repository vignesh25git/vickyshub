package com.vickyshub.leave.actual;

import java.util.List;

public record LeaveActualBoardDto(
		List<Row> rows,
		int count,
		double days,
		double CL,
		double EL,
		double SL) {

	public record Row(ActualLeaveDto leave, double days) {
	}
}
