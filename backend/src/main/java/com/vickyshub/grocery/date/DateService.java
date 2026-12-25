package com.vickyshub.grocery.date;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;

import com.vickyshub.grocery.common.GroceryUsers;
import com.vickyshub.grocery.common.PurchaseCalculator;
import com.vickyshub.grocery.purchase.Purchase;
import com.vickyshub.grocery.purchase.PurchaseMapper;
import com.vickyshub.grocery.purchase.PurchaseRepository;

@Service
public class DateService {

	private final GroceryUsers users;
	private final PurchaseRepository purchases;
	private final PurchaseMapper mapper;
	private final PurchaseCalculator calculator;

	public DateService(
			GroceryUsers users,
			PurchaseRepository purchases,
			PurchaseMapper mapper,
			PurchaseCalculator calculator) {
		this.users = users;
		this.purchases = purchases;
		this.mapper = mapper;
		this.calculator = calculator;
	}

	public DateTotalsResponse totals(String username) {
		List<Purchase> rows = purchases.findAllForUser(users.idOf(username));
		Map<String, BigDecimal> totals = new TreeMap<>(Comparator.reverseOrder());
		for (Purchase row : rows) {
			totals.merge(row.getPurchaseDate().toString(), row.getPrice(), BigDecimal::add);
		}
		List<DateTotalsResponse.DateTotal> list = totals.entrySet().stream()
				.map(entry -> new DateTotalsResponse.DateTotal(entry.getKey(), entry.getValue()))
				.toList();
		return new DateTotalsResponse(
				new ArrayList<>(totals.keySet()),
				totals.size(),
				rows.size(),
				rows.stream().map(Purchase::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add),
				list);
	}

	public DateDetailResponse detail(String username, LocalDate date) {
		List<Purchase> allRows = purchases.findAllForUser(users.idOf(username));
		Map<String, List<Purchase>> byItem = new LinkedHashMap<>();
		for (Purchase row : allRows) {
			byItem.computeIfAbsent(row.getItem().getName(), key -> new ArrayList<>()).add(row);
		}
		byItem.values().forEach(list -> list.sort(Comparator
				.comparing(Purchase::getPurchaseDate)
				.thenComparing(Purchase::getId)));

		List<String> dayNames = byItem.entrySet().stream()
				.filter(entry -> entry.getValue().stream().anyMatch(row -> row.getPurchaseDate().equals(date)))
				.map(Map.Entry::getKey)
				.sorted(String.CASE_INSENSITIVE_ORDER)
				.toList();

		List<DateDetailResponse.ItemDay> itemsOnDay = new ArrayList<>();
		for (String name : dayNames) {
			List<Purchase> history = byItem.get(name);
			List<Purchase> todays = history.stream().filter(row -> row.getPurchaseDate().equals(date)).toList();
			List<Purchase> before = history.stream().filter(row -> row.getPurchaseDate().isBefore(date)).toList();
			Purchase lastBuy = todays.get(todays.size() - 1);
			itemsOnDay.add(new DateDetailResponse.ItemDay(
					name,
					statusOf(todays, before),
					String.join(" + ", todays.stream().map(this::qtyLabel).toList()),
					history.size(),
					lastBuy.getPrice(),
					calculator.perUnit(lastBuy.getPrice(), lastBuy.getQty()),
					lastBuy.resolvedUnit(),
					history.stream().map(Purchase::resolvedUnit).distinct().toList(),
					changeText(history, date, false),
					changeText(history, date, true),
					history.stream().map(mapper::toResponse).toList()));
		}
		return new DateDetailResponse(date.toString(), itemsOnDay);
	}

	private String qtyLabel(Purchase purchase) {
		return purchase.getQty().stripTrailingZeros().toPlainString() + " " + purchase.resolvedUnit();
	}

	private String statusOf(List<Purchase> todays, List<Purchase> before) {
		if (before.isEmpty()) {
			return "new";
		}
		Purchase today = todays.get(todays.size() - 1);
		Purchase previous = before.get(before.size() - 1);
		if (!calculator.unitKind(today.resolvedUnit()).equals(calculator.unitKind(previous.resolvedUnit()))) {
			return "same";
		}
		BigDecimal diff = comparable(today).subtract(comparable(previous));
		if (diff.abs().compareTo(new BigDecimal("0.005")) < 0) {
			return "same";
		}
		return diff.compareTo(BigDecimal.ZERO) > 0 ? "up" : "down";
	}

	private String changeText(List<Purchase> history, LocalDate date, boolean unit) {
		List<Purchase> before = history.stream().filter(row -> row.getPurchaseDate().isBefore(date)).toList();
		if (before.isEmpty()) {
			return "First time bought";
		}
		Purchase last = before.get(before.size() - 1);
		Purchase today = history.stream().filter(row -> row.getPurchaseDate().equals(date)).toList().getLast();
		if (unit && !calculator.unitKind(today.resolvedUnit()).equals(calculator.unitKind(last.resolvedUnit()))) {
			return "Cannot compare different unit kinds";
		}
		BigDecimal current = unit ? comparable(today) : today.getPrice();
		BigDecimal previous = unit ? comparable(last) : last.getPrice();
		BigDecimal diff = current.subtract(previous);
		if (diff.abs().compareTo(new BigDecimal("0.005")) < 0) {
			return "Same as " + last.getPurchaseDate();
		}
		return (diff.compareTo(BigDecimal.ZERO) > 0 ? "up " : "down ") + calculator.money(diff.abs()) + " vs " + last.getPurchaseDate();
	}

	private BigDecimal comparable(Purchase purchase) {
		return calculator.comparablePerUnit(purchase.getPrice(), purchase.getQty(), purchase.resolvedUnit());
	}
}
