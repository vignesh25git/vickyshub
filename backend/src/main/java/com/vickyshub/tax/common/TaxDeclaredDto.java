package com.vickyshub.tax.common;

public record TaxDeclaredDto(
		Double c80,
		Double c80Capped,
		Double c80OfficeRaw,
		Double nps1b,
		Double nps2,
		Double via,
		Double hra,
		Double food,
		Double pf,
		Double rent,
		Double hpLoss,
		Double other,
		Double tta) {
}
