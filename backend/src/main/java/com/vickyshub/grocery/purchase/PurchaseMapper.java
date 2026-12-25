package com.vickyshub.grocery.purchase;

import org.springframework.stereotype.Component;

import com.vickyshub.grocery.common.PurchaseCalculator;

@Component
public class PurchaseMapper {

	private final PurchaseCalculator calculator;

	public PurchaseMapper(PurchaseCalculator calculator) {
		this.calculator = calculator;
	}

	public PurchaseResponse toResponse(Purchase purchase) {
		String unit = purchase.resolvedUnit();
		return new PurchaseResponse(
				purchase.getId(),
				purchase.getItem().getName(),
				purchase.getPrice(),
				purchase.getQty(),
				unit,
				purchase.getPurchaseDate(),
				purchase.getStore() == null ? "" : purchase.getStore().getName(),
				calculator.perUnit(purchase.getPrice(), purchase.getQty()),
				calculator.comparablePerUnit(purchase.getPrice(), purchase.getQty(), unit),
				calculator.comparableUnit(unit));
	}
}
