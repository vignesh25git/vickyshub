package com.vickyshub.tax.calc;

import java.math.BigDecimal;
import java.util.List;

final class TaxNum {

	private TaxNum() {
	}

	static double num(Object value) {
		if (value == null || String.valueOf(value).isBlank()) {
			return 0;
		}
		try {
			return Math.max(0, Double.parseDouble(String.valueOf(value).replace(",", "")));
		}
		catch (Exception ex) {
			return 0;
		}
	}

	static boolean bool(Object value) {
		if (value instanceof Boolean flag) {
			return flag;
		}
		return "true".equalsIgnoreCase(String.valueOf(value));
	}

	static BigDecimal bd(double value) {
		return BigDecimal.valueOf(value);
	}

	static String nvl(String value, String fallback) {
		return value == null || value.isBlank() ? fallback : value;
	}

	static <T> List<T> list(List<T> value) {
		return value == null ? List.of() : value;
	}
}
