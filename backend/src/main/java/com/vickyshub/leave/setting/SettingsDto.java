package com.vickyshub.leave.setting;

import java.util.List;
import java.util.Map;

public record SettingsDto(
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
