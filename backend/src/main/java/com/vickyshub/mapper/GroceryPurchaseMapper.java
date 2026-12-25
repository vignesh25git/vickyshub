package com.vickyshub.mapper;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

import com.vickyshub.dto.GroceryPurchaseResponse;
import com.vickyshub.entity.GroceryPurchase;

@Component
public class GroceryPurchaseMapper {

	public GroceryPurchaseResponse toResponse(GroceryPurchase purchase) {
		BigDecimal qty = purchase.getQty() == null || purchase.getQty().compareTo(BigDecimal.ZERO) == 0
				? BigDecimal.ONE
				: purchase.getQty();
		BigDecimal perUnit = purchase.getPrice().divide(qty, 2, RoundingMode.HALF_UP);
		return new GroceryPurchaseResponse(
				purchase.getId(),
				purchase.getItem().getName(),
				purchase.getPrice(),
				purchase.getQty(),
				purchase.getUnit(),
				purchase.getPurchaseDate(),
				purchase.getStore() == null ? "" : purchase.getStore().getName(),
				perUnit);
	}
}
