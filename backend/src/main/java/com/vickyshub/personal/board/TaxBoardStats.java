package com.vickyshub.personal.board;

import java.math.BigDecimal;

public record TaxBoardStats(
		BigDecimal loggedTotal,
		int entryCount,
		String nextDue,
		String nextTitle,
		String lastPaidOn,
		BigDecimal lastAmount) {
}
