package com.vickyshub.grocery.unit;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.vickyshub.exception.ApiException;

@Component
public class UnitNormalizer {

	public static final String ALLOWED = "kg, g, L, ml, pcs, pack, bunch, dozen";

	private static final Map<String, String> ALIASES = Map.ofEntries(
			Map.entry("kg", "kg"), Map.entry("kgs", "kg"), Map.entry("kilogram", "kg"), Map.entry("kilograms", "kg"),
			Map.entry("g", "g"), Map.entry("gm", "g"), Map.entry("gms", "g"), Map.entry("gram", "g"), Map.entry("grams", "g"),
			Map.entry("l", "L"), Map.entry("lt", "L"), Map.entry("ltr", "L"), Map.entry("litre", "L"), Map.entry("litres", "L"),
			Map.entry("liter", "L"), Map.entry("liters", "L"),
			Map.entry("ml", "ml"),
			Map.entry("pcs", "pcs"), Map.entry("pc", "pcs"), Map.entry("piece", "pcs"), Map.entry("pieces", "pcs"),
			Map.entry("nos", "pcs"), Map.entry("no", "pcs"),
			Map.entry("pack", "pack"), Map.entry("packs", "pack"), Map.entry("packet", "pack"), Map.entry("packets", "pack"),
			Map.entry("bunch", "bunch"), Map.entry("dozen", "dozen"));

	public Optional<String> findKnown(String unit) {
		if (unit == null || unit.isBlank()) {
			return Optional.empty();
		}
		return Optional.ofNullable(ALIASES.get(unit.trim().toLowerCase(Locale.ROOT)));
	}

	public String requireKnown(String unit) {
		return findKnown(unit).orElseThrow(() -> new ApiException(
				HttpStatus.BAD_REQUEST,
				"Unit must be one of " + ALLOWED));
	}

	public boolean isKnown(String unit) {
		return findKnown(unit).isPresent();
	}
}
