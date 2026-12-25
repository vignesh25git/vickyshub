package com.vickyshub.grocery.backup;

import java.util.List;

import com.vickyshub.grocery.purchase.PurchaseRequest;

public record BackupRequest(
		List<PurchaseRequest> purchases,
		List<String> okPairs) {
}
