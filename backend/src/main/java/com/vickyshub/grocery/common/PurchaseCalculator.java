package com.vickyshub.grocery.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

@Component
public class PurchaseCalculator {

	public BigDecimal perUnit(BigDecimal price, BigDecimal qty) {
		BigDecimal safeQty = qty == null || qty.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ONE : qty;
		return price.divide(safeQty, 2, RoundingMode.HALF_UP);
	}

	public String unitKind(String unit) {
		if (unit == null) {
			return "";
		}
		return switch (unit) {
			case "kg", "g" -> "mass";
			case "L", "ml" -> "volume";
			default -> unit;
		};
	}

	public String comparableUnit(String unit) {
		return switch (unitKind(unit)) {
			case "mass" -> "kg";
			case "volume" -> "L";
			default -> unit;
		};
	}

	public BigDecimal comparableQty(BigDecimal qty, String unit) {
		BigDecimal safeQty = qty == null ? BigDecimal.ZERO : qty;
		if ("g".equals(unit) || "ml".equals(unit)) {
			return safeQty.divide(BigDecimal.valueOf(1000), 6, RoundingMode.HALF_UP);
		}
		return safeQty;
	}

	public BigDecimal comparablePerUnit(BigDecimal price, BigDecimal qty, String unit) {
		BigDecimal comparableQty = comparableQty(qty, unit);
		if (comparableQty.compareTo(BigDecimal.ZERO) == 0) {
			comparableQty = BigDecimal.ONE;
		}
		return price.divide(comparableQty, 2, RoundingMode.HALF_UP);
	}

	public boolean sameKind(List<String> units) {
		if (units == null || units.isEmpty()) {
			return true;
		}
		String first = unitKind(units.get(0));
		return units.stream().allMatch(unit -> Objects.equals(first, unitKind(unit)));
	}

	public BigDecimal total(List<BigDecimal> prices) {
		return prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	public String money(BigDecimal value) {
		return "₹" + value.setScale(2, RoundingMode.HALF_UP).toPlainString();
	}
}
