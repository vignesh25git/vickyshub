package com.vickyshub.personal.board;

import java.math.BigDecimal;

public record UtilityBoardStats(
		int activeCount,
		BigDecimal monthEstimate,
		String nextDue,
		String nextName,
		BigDecimal nextAmount,
		int soonCount) {
}
