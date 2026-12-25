package com.vickyshub.personal.board;

import com.vickyshub.personal.card.CcPaymentDto;
import com.vickyshub.personal.card.CreditCardDto;

public record CardBoardRow(
		CreditCardDto card,
		String billingLabel,
		boolean statementGenerated,
		Integer statementDays,
		Integer dueDays,
		String statusPill,
		String statusLabel,
		CcPaymentDto payment,
		boolean reviewed) {
}
