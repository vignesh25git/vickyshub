package com.vickyshub.tax.common;

public record TaxTotalsDto(
		Double basic,
		Double hra,
		Double special,
		Double conveyance,
		Double medical,
		Double payout,
		Double arrears,
		Double food,
		Double pf,
		Double vpf,
		Double pt,
		Double it,
		Double hraEx,
		Double foodEx,
		Double grossCore,
		Double gross) {
}
