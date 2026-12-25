package com.vickyshub.grocery.item;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.vickyshub.exception.ApiException;
import com.vickyshub.grocery.common.GroceryUsers;
import com.vickyshub.grocery.common.PurchaseCalculator;
import com.vickyshub.grocery.correction.ItemNameMatcher;
import com.vickyshub.grocery.purchase.Purchase;
import com.vickyshub.grocery.purchase.PurchaseMapper;
import com.vickyshub.grocery.purchase.PurchaseRepository;

@Service
public class ItemService {

	private final GroceryUsers users;
	private final ItemRepository items;
	private final PurchaseRepository purchases;
	private final PurchaseMapper mapper;
	private final PurchaseCalculator calculator;
	private final ItemNameMatcher names;
	private final ItemMapper itemMapper;

	public ItemService(
			GroceryUsers users,
			ItemRepository items,
			PurchaseRepository purchases,
			PurchaseMapper mapper,
			PurchaseCalculator calculator,
			ItemNameMatcher names,
			ItemMapper itemMapper) {
		this.users = users;
		this.items = items;
		this.purchases = purchases;
		this.mapper = mapper;
		this.calculator = calculator;
		this.names = names;
		this.itemMapper = itemMapper;
	}

	public List<String> names(String username) {
		return items.findByUserIdOrderByNameAsc(users.idOf(username)).stream().map(itemMapper::toName).toList();
	}

	public Item findOrCreate(Long userId, String name, String unit) {
		String clean = names.normalizeName(name);
		return items.findByUserIdAndNameIgnoreCase(userId, clean).orElseGet(() -> {
			Item item = new Item();
			item.setUserId(userId);
			item.setName(clean);
			item.setDefaultUnit(unit);
			item.setDefaultUnitCode(unit);
			return items.save(item);
		});
	}

	public ItemHistoryResponse history(String username, String name) {
		List<Purchase> rows = purchases.findForUserAndItem(users.idOf(username), name);
		if (rows.isEmpty()) {
			throw new ApiException(HttpStatus.NOT_FOUND, "No purchases for that item");
		}
		List<BigDecimal> prices = rows.stream().map(Purchase::getPrice).toList();
		BigDecimal last = prices.get(prices.size() - 1);
		BigDecimal previous = prices.size() > 1 ? prices.get(prices.size() - 2) : last;
		BigDecimal change = last.subtract(previous);
		String changeLabel = prices.size() < 2
				? "Need another buy to compare"
				: change.compareTo(BigDecimal.ZERO) == 0
						? "Same as last time"
						: (change.compareTo(BigDecimal.ZERO) > 0 ? "+" : "") + calculator.money(change) + " vs last buy";
		BigDecimal average = prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
				.divide(BigDecimal.valueOf(prices.size()), 2, RoundingMode.HALF_UP);
		List<String> units = rows.stream().map(Purchase::resolvedUnit).distinct().toList();
		boolean comparable = calculator.sameKind(units);
		List<BigDecimal> perUnits = rows.stream()
				.map(row -> calculator.comparablePerUnit(row.getPrice(), row.getQty(), row.resolvedUnit()))
				.toList();
		String perUnitLabel = comparable
				? "per 1 " + calculator.comparableUnit(units.get(0))
				: "Mixed unit kinds cannot be compared";
		return new ItemHistoryResponse(
				rows.get(0).getItem().getName(),
				last,
				prices.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO),
				prices.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO),
				average,
				comparable ? perUnits.stream().min(BigDecimal::compareTo).orElse(null) : null,
				comparable ? perUnits.stream().max(BigDecimal::compareTo).orElse(null) : null,
				perUnitLabel,
				comparable,
				rows.size(),
				change,
				changeLabel,
				units,
				rows.stream().map(mapper::toResponse).toList());
	}
}
