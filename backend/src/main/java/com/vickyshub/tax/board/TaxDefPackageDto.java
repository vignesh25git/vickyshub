package com.vickyshub.tax.board;

public record TaxDefPackageDto(
		Double taxGrossM,
		Double taxGrossA,
		Double pfM,
		Double pfA,
		Double grossCompM,
		Double grossCompA,
		Double ctc,
		Double incentive,
		String taxGrossHint) {
}
