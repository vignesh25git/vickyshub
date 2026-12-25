package com.vickyshub.grocery.dashboard;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.vickyshub.grocery.common.GroceryUsers;
import com.vickyshub.grocery.purchase.Purchase;
import com.vickyshub.grocery.purchase.PurchaseRepository;

@Service
public class DashboardService {

	private final GroceryUsers users;
	private final PurchaseRepository purchases;

	public DashboardService(GroceryUsers users, PurchaseRepository purchases) {
		this.users = users;
		this.purchases = purchases;
	}

	public DashboardResponse dashboard(String username) {
		List<Purchase> rows = purchases.findAllForUser(users.idOf(username));
		int itemCount = (int) rows.stream().map(row -> row.getItem().getName().toLowerCase()).distinct().count();
		BigDecimal total = rows.stream().map(Purchase::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
		return new DashboardResponse(itemCount, rows.size(), total, rows.isEmpty());
	}
}
