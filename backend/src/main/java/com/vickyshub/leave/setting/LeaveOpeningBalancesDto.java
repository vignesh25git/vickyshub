package com.vickyshub.leave.setting;


public record LeaveOpeningBalancesDto(
		String asOf,
		double clAvailable,
		double elCarry,
		double elYear,
		double slAvailable,
		String slAsOf) {
}
