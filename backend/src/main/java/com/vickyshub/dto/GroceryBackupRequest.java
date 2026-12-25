package com.vickyshub.dto;

import java.util.List;

public record GroceryBackupRequest(
		List<GroceryPurchaseRequest> purchases,
		List<String> okPairs) {
}
