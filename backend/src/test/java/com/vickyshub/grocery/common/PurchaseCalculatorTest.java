package com.vickyshub.grocery.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

class PurchaseCalculatorTest {

	private final PurchaseCalculator calculator = new PurchaseCalculator();

	@Test
	void priceIsTotalPaidAndPerUnitDividesByQuantity() {
		assertEquals(new BigDecimal("50.00"), calculator.perUnit(new BigDecimal("100.00"), new BigDecimal("2")));
	}

	@Test
	void convertsGramsToKilogramsAndMillilitresToLitres() {
		assertEquals(new BigDecimal("80.00"), calculator.comparablePerUnit(new BigDecimal("40.00"), new BigDecimal("500"), "g"));
		assertEquals(new BigDecimal("60.00"), calculator.comparablePerUnit(new BigDecimal("30.00"), new BigDecimal("500"), "ml"));
		assertEquals("kg", calculator.comparableUnit("g"));
		assertEquals("L", calculator.comparableUnit("ml"));
	}

	@Test
	void neverComparesDifferentUnitKinds() {
		assertTrue(calculator.sameKind(List.of("kg", "g")));
		assertTrue(calculator.sameKind(List.of("L", "ml")));
		assertFalse(calculator.sameKind(List.of("kg", "L")));
		assertFalse(calculator.sameKind(List.of("pack", "pcs")));
	}
}
