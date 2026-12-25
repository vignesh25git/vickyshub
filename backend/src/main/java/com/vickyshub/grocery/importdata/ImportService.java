package com.vickyshub.grocery.importdata;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.grocery.common.GroceryUsers;
import com.vickyshub.grocery.purchase.PurchaseRequest;
import com.vickyshub.grocery.purchase.PurchaseService;

@Service
public class ImportService {

	private final GroceryUsers users;
	private final PurchaseService purchases;

	public ImportService(GroceryUsers users, PurchaseService purchases) {
		this.users = users;
		this.purchases = purchases;
	}

	@Transactional
	public ImportResponse importPurchases(String username, List<PurchaseRequest> incoming) {
		Long userId = users.idOf(username);
		int added = 0;
		int skipped = 0;
		int invalid = 0;
		if (incoming == null) {
			return new ImportResponse(0, 0, 0);
		}
		for (PurchaseRequest request : incoming) {
			try {
				PurchaseRequest clean = purchases.validate(request);
				if (purchases.duplicate(userId, clean)) {
					skipped++;
					continue;
				}
				purchases.saveForUser(userId, clean);
				added++;
			}
			catch (RuntimeException ex) {
				invalid++;
			}
		}
		return new ImportResponse(added, skipped, invalid);
	}
}
