package com.vickyshub.personal.utility;

import java.math.BigDecimal;

public record UtilityDto(
		String id,
		String name,
		String type,
		String account,
		BigDecimal amount,
		String cycle,
		Integer validityDays,
		String startDate,
		String lastPaid,
		String nextDue,
		String status,
		String notes,
		String familyId,
		String role) {
}
