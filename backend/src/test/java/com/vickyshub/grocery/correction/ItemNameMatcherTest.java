package com.vickyshub.grocery.correction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ItemNameMatcherTest {

	private final ItemNameMatcher matcher = new ItemNameMatcher();

	@Test
	void findsSimilarNamesAndNormalizesSpaces() {
		assertTrue(matcher.similarNames("Sivaji Rice", "sivajirice"));
		assertFalse(matcher.similarNames("Rice", "Milk"));
		assertEquals("toor dal", matcher.caseSpaceKey("  Toor   Dal "));
	}
}
