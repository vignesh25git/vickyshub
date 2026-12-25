package com.vickyshub.dto;

public record LeaveOpeningBalancesDto(
		String asOf,
		double clAvailable,
		double elCarry,
		double elYear,
		double slAvailable,
		String slAsOf) {
}
