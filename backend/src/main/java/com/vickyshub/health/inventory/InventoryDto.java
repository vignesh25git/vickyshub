package com.vickyshub.health.inventory;

import java.math.BigDecimal;

public record InventoryDto(
		String id,
		String med,
		BigDecimal qty,
		BigDecimal minQty,
		String unit,
		String purchase,
		String expiry,
		String lastUpdated,
		String status,
		String runOutDate,
		Boolean active) {
}
