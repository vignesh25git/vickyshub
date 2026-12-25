package com.vickyshub.tax.earning;

import java.math.BigDecimal;

public record TaxMonthDto(
		BigDecimal basic,
		BigDecimal hra,
		BigDecimal special,
		BigDecimal conveyance,
		BigDecimal medical,
		BigDecimal payout,
		BigDecimal arrears,
		BigDecimal food,
		BigDecimal pf,
		BigDecimal vpf,
		BigDecimal pt,
		BigDecimal it,
		BigDecimal hraEx,
		BigDecimal foodEx) {
}
