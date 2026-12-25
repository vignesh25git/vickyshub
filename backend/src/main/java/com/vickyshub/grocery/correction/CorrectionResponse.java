package com.vickyshub.grocery.correction;

import java.util.List;

import com.vickyshub.grocery.purchase.PurchaseResponse;

public record CorrectionResponse(
		List<Group> open,
		int dismissed) {

	public record Group(List<NameInfo> names) {
	}

	public record NameInfo(String name, int count, List<PurchaseResponse> purchases) {
	}
}
