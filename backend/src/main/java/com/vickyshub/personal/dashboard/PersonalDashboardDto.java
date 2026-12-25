package com.vickyshub.personal.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record PersonalDashboardDto(
		int overdueCount,
		int soonCount,
		BigDecimal iOwe,
		BigDecimal owedMe,
		BigDecimal monthSpend,
		int monthExpenseCount,
		long subMonthly,
		int activeSubCount,
		List<PersonalEventDto> attention,
		List<PersonalEventDto> upcoming,
		PersonalBadgesDto badges,
		boolean empty) {
}
