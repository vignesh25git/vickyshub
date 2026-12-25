package com.vickyshub.leave.dashboard;

import java.util.List;

public record LeaveBalancesListDto(int year, String openingAsOf, String hint, List<Row> rows) {

	public record Row(String name, double balance, String expiry, String detail, boolean total) {
	}
}
