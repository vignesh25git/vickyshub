package com.vickyshub.dto;

import java.util.List;
import java.util.Map;

public record LeaveSettingsDto(
		int year,
		double clAllocation,
		double elAccrual,
		double slAccrual,
		double slMax,
		boolean carryForward,
		double elBroughtForward,
		List<Integer> weekends,
		String theme,
		Map<String, String> colors,
		LeaveOpeningBalancesDto openingBalances) {
}
