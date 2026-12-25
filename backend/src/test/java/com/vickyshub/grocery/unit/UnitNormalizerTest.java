package com.vickyshub.grocery.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.vickyshub.exception.ApiException;

class UnitNormalizerTest {

	private final UnitNormalizer units = new UnitNormalizer();

	@Test
	void mapsKnownAliases() {
		assertEquals("kg", units.requireKnown("kgs"));
		assertEquals("L", units.requireKnown("litre"));
		assertEquals("pcs", units.requireKnown("pc"));
	}

	@Test
	void rejectsUnknownAndBlankUnits() {
		ApiException unknown = assertThrows(ApiException.class, () -> units.requireKnown("bag"));
		assertTrue(unknown.getMessage().contains("Unit must be one of"));
		assertThrows(ApiException.class, () -> units.requireKnown(""));
		assertThrows(ApiException.class, () -> units.requireKnown(null));
	}
}
