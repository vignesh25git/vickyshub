package com.vickyshub.grocery.unit;

import org.springframework.stereotype.Service;

@Service
public class UnitService {

	private final UnitNormalizer normalizer;

	public UnitService(UnitNormalizer normalizer) {
		this.normalizer = normalizer;
	}

	public String requireKnown(String unit) {
		return normalizer.requireKnown(unit);
	}
}
