package com.vickyshub.dto;

import java.util.List;

public record GroceryCorrectionResponse(
		List<Group> open,
		int dismissed) {

	public record Group(List<NameInfo> names) {
	}

	public record NameInfo(String name, int count, List<GroceryPurchaseResponse> purchases) {
	}
}
