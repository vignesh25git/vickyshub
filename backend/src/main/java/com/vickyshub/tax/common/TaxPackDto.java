package com.vickyshub.tax.common;

import java.util.List;

public record TaxPackDto(
		Double std,
		Double hraEx,
		Double foodEx,
		Double gti,
		Double ti,
		Double tax,
		Double rebateAmt,
		Double cess,
		Double total,
		List<TaxSlabRowDto> rows,
		Double hp,
		Double c80,
		Double nps1b,
		Double nps2,
		Double via,
		Double otherInc,
		Double tta,
		Double dividend,
		Double otSt,
		TaxCgDto cg,
		TaxStockDto st) {
}
