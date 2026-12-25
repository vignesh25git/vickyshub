package com.vickyshub.leave.dashboard;


public record LeaveBalancesDto(
		String asOf,
		String openingAsOf,
		int monthsAccrued,
		double accruedEL,
		Cl CL,
		El EL,
		Sl SL,
		Total total) {

	public record Cl(double total, double used, double available) {
	}

	public record El(
			double broughtForward,
			double currentYearEarned,
			double openingYear,
			double accrued,
			double earned,
			double used,
			double usedFromCarry,
			double usedFromCurrent,
			double carryRemaining,
			double currentRemaining,
			double available,
			boolean carryForwardEnabled) {
	}

	public record Sl(
			double earned,
			double used,
			double takenYtd,
			double available,
			double max,
			boolean capped,
			double opening,
			String asOf) {
	}

	public record Total(double available, double used, double earned, double utilization) {
	}
}
