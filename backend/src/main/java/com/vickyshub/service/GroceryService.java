package com.vickyshub.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.dto.GroceryCorrectionResponse;
import com.vickyshub.dto.GroceryDashboardResponse;
import com.vickyshub.dto.GroceryDateDetailResponse;
import com.vickyshub.dto.GroceryDateTotalsResponse;
import com.vickyshub.dto.GroceryImportResponse;
import com.vickyshub.dto.GroceryItemHistoryResponse;
import com.vickyshub.dto.GroceryPurchaseListResponse;
import com.vickyshub.dto.GroceryPurchaseRequest;
import com.vickyshub.dto.GroceryPurchaseResponse;
import com.vickyshub.entity.GroceryItem;
import com.vickyshub.entity.GroceryOkPair;
import com.vickyshub.entity.GroceryPurchase;
import com.vickyshub.entity.GroceryStore;
import com.vickyshub.exception.ApiException;
import com.vickyshub.mapper.GroceryPurchaseMapper;
import com.vickyshub.repository.GroceryItemRepository;
import com.vickyshub.repository.GroceryOkPairRepository;
import com.vickyshub.repository.GroceryPurchaseRepository;
import com.vickyshub.repository.GroceryStoreRepository;

@Service
public class GroceryService {

	private static final Map<String, String> UNIT_ALIASES = Map.ofEntries(
			Map.entry("kg", "kg"), Map.entry("kgs", "kg"), Map.entry("kilogram", "kg"), Map.entry("kilograms", "kg"),
			Map.entry("g", "g"), Map.entry("gm", "g"), Map.entry("gms", "g"), Map.entry("gram", "g"), Map.entry("grams", "g"),
			Map.entry("l", "L"), Map.entry("lt", "L"), Map.entry("ltr", "L"), Map.entry("litre", "L"), Map.entry("litres", "L"),
			Map.entry("liter", "L"), Map.entry("liters", "L"),
			Map.entry("ml", "ml"),
			Map.entry("pcs", "pcs"), Map.entry("pc", "pcs"), Map.entry("piece", "pcs"), Map.entry("pieces", "pcs"),
			Map.entry("nos", "pcs"), Map.entry("no", "pcs"),
			Map.entry("pack", "pack"), Map.entry("packs", "pack"), Map.entry("packet", "pack"), Map.entry("packets", "pack"),
			Map.entry("bunch", "bunch"), Map.entry("dozen", "dozen"));

	private final UserService users;
	private final GroceryPurchaseRepository purchases;
	private final GroceryItemRepository items;
	private final GroceryStoreRepository stores;
	private final GroceryOkPairRepository okPairs;
	private final GroceryPurchaseMapper mapper;

	public GroceryService(
			UserService users,
			GroceryPurchaseRepository purchases,
			GroceryItemRepository items,
			GroceryStoreRepository stores,
			GroceryOkPairRepository okPairs,
			GroceryPurchaseMapper mapper) {
		this.users = users;
		this.purchases = purchases;
		this.items = items;
		this.stores = stores;
		this.okPairs = okPairs;
		this.mapper = mapper;
	}

	public GroceryDashboardResponse dashboard(String username) {
		List<GroceryPurchase> rows = all(username);
		return new GroceryDashboardResponse(itemNames(rows).size(), rows.size(), total(rows), rows.isEmpty());
	}

	public GroceryPurchaseListResponse list(String username, LocalDate date) {
		Long userId = userId(username);
		List<GroceryPurchase> rows = date == null ? purchases.findAllForUser(userId) : purchases.findForUserOnDate(userId, date);
		List<GroceryPurchase> allRows = date == null ? rows : purchases.findAllForUser(userId);
		List<String> dates = allRows.stream().map(row -> row.getPurchaseDate().toString()).distinct().toList();
		return new GroceryPurchaseListResponse(
				rows.stream().map(mapper::toResponse).toList(),
				dates,
				rows.size(),
				itemNames(rows).size(),
				total(rows),
				allRows.isEmpty());
	}

	public List<String> itemNames(String username) {
		return itemNames(all(username));
	}

	public GroceryItemHistoryResponse history(String username, String name) {
		List<GroceryPurchase> rows = purchases.findForUserAndItem(userId(username), name);
		if (rows.isEmpty()) {
			throw new ApiException(HttpStatus.NOT_FOUND, "No purchases for that item");
		}
		List<BigDecimal> prices = rows.stream().map(GroceryPurchase::getPrice).toList();
		BigDecimal last = prices.get(prices.size() - 1);
		BigDecimal previous = prices.size() > 1 ? prices.get(prices.size() - 2) : last;
		BigDecimal change = last.subtract(previous);
		String changeLabel = prices.size() < 2
				? "Need another buy to compare"
				: change.compareTo(BigDecimal.ZERO) == 0
						? "Same as last time"
						: (change.compareTo(BigDecimal.ZERO) > 0 ? "+" : "") + money(change) + " vs last buy";
		BigDecimal average = prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
				.divide(BigDecimal.valueOf(prices.size()), 2, RoundingMode.HALF_UP);
		List<String> units = rows.stream().map(GroceryPurchase::getUnit).distinct().toList();
		return new GroceryItemHistoryResponse(
				rows.get(0).getItem().getName(),
				last,
				prices.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO),
				prices.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO),
				average,
				rows.size(),
				change,
				changeLabel,
				units,
				rows.stream().map(mapper::toResponse).toList());
	}

	public GroceryDateTotalsResponse dateTotals(String username) {
		List<GroceryPurchase> rows = all(username);
		Map<String, BigDecimal> totals = new TreeMap<>(Comparator.reverseOrder());
		for (GroceryPurchase row : rows) {
			String date = row.getPurchaseDate().toString();
			totals.merge(date, row.getPrice(), BigDecimal::add);
		}
		List<GroceryDateTotalsResponse.DateTotal> list = totals.entrySet().stream()
				.map(entry -> new GroceryDateTotalsResponse.DateTotal(entry.getKey(), entry.getValue()))
				.toList();
		return new GroceryDateTotalsResponse(
				new ArrayList<>(totals.keySet()),
				totals.size(),
				rows.size(),
				total(rows),
				list);
	}

	public GroceryDateDetailResponse dateDetail(String username, LocalDate date) {
		List<GroceryPurchase> allRows = all(username);
		Map<String, List<GroceryPurchase>> byItem = new LinkedHashMap<>();
		for (GroceryPurchase row : allRows) {
			byItem.computeIfAbsent(row.getItem().getName(), key -> new ArrayList<>()).add(row);
		}
		byItem.values().forEach(list -> list.sort(Comparator
				.comparing(GroceryPurchase::getPurchaseDate)
				.thenComparing(GroceryPurchase::getId)));

		List<String> dayNames = byItem.entrySet().stream()
				.filter(entry -> entry.getValue().stream().anyMatch(row -> row.getPurchaseDate().equals(date)))
				.map(Map.Entry::getKey)
				.sorted(String.CASE_INSENSITIVE_ORDER)
				.toList();

		List<GroceryDateDetailResponse.ItemDay> itemsOnDay = new ArrayList<>();
		for (String name : dayNames) {
			List<GroceryPurchase> history = byItem.get(name);
			List<GroceryPurchase> todays = history.stream().filter(row -> row.getPurchaseDate().equals(date)).toList();
			List<GroceryPurchase> before = history.stream().filter(row -> row.getPurchaseDate().isBefore(date)).toList();
			GroceryPurchase lastBuy = todays.get(todays.size() - 1);
			String status = statusOf(todays, before);
			String qtyLabel = String.join(" + ", todays.stream().map(this::qtyLabel).toList());
			List<String> units = history.stream().map(GroceryPurchase::getUnit).distinct().toList();
			itemsOnDay.add(new GroceryDateDetailResponse.ItemDay(
					name,
					status,
					qtyLabel,
					history.size(),
					lastBuy.getPrice(),
					perUnit(lastBuy),
					lastBuy.getUnit(),
					units,
					changeText(history, date, false),
					changeText(history, date, true),
					history.stream().map(mapper::toResponse).toList()));
		}
		return new GroceryDateDetailResponse(date.toString(), itemsOnDay);
	}

	public GroceryCorrectionResponse corrections(String username) {
		List<GroceryPurchase> rows = all(username);
		List<String> names = itemNames(rows);
		Set<String> ok = new HashSet<>();
		for (GroceryOkPair pair : okPairs.findByUserId(userId(username))) {
			ok.add(pairKey(pair.getLeftName(), pair.getRightName()));
		}
		int[] parent = new int[names.size()];
		for (int i = 0; i < parent.length; i++) {
			parent[i] = i;
		}
		int dismissed = 0;
		for (int i = 0; i < names.size(); i++) {
			for (int j = i + 1; j < names.size(); j++) {
				if (!similarNames(names.get(i), names.get(j))) {
					continue;
				}
				if (ok.contains(pairKey(names.get(i), names.get(j)))) {
					dismissed++;
					continue;
				}
				parent[find(parent, i)] = find(parent, j);
			}
		}
		Map<Integer, List<String>> buckets = new LinkedHashMap<>();
		for (int i = 0; i < names.size(); i++) {
			buckets.computeIfAbsent(find(parent, i), key -> new ArrayList<>()).add(names.get(i));
		}
		List<GroceryCorrectionResponse.Group> open = buckets.values().stream()
				.filter(group -> group.size() > 1)
				.map(group -> new GroceryCorrectionResponse.Group(group.stream().map(name -> {
					List<GroceryPurchaseResponse> itemRows = rows.stream()
							.filter(row -> row.getItem().getName().equalsIgnoreCase(name))
							.sorted(Comparator.comparing(GroceryPurchase::getPurchaseDate).reversed()
									.thenComparing(GroceryPurchase::getId).reversed())
							.map(mapper::toResponse)
							.toList();
					return new GroceryCorrectionResponse.NameInfo(name, itemRows.size(), itemRows);
				}).toList()))
				.toList();
		return new GroceryCorrectionResponse(open, dismissed);
	}

	@Transactional
	public GroceryPurchaseResponse create(String username, GroceryPurchaseRequest request) {
		return mapper.toResponse(savePurchase(userId(username), null, request));
	}

	@Transactional
	public GroceryPurchaseResponse update(String username, Long id, GroceryPurchaseRequest request) {
		return mapper.toResponse(savePurchase(userId(username), id, request));
	}

	@Transactional
	public void delete(String username, Long id) {
		GroceryPurchase purchase = purchases.findByIdAndUserId(id, userId(username))
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Purchase not found"));
		GroceryItem item = purchase.getItem();
		GroceryStore store = purchase.getStore();
		purchases.delete(purchase);
		purchases.flush();
		if (item != null && !purchases.existsByItem_Id(item.getId())) {
			items.delete(item);
		}
		if (store != null && !purchases.existsByStore_Id(store.getId())) {
			stores.delete(store);
		}
	}

	@Transactional
	public void markOk(String username, List<String> names) {
		Long userId = userId(username);
		for (int i = 0; i < names.size(); i++) {
			for (int j = i + 1; j < names.size(); j++) {
				String[] pair = orderedPair(names.get(i), names.get(j));
				if (!okPairs.existsByUserIdAndLeftNameAndRightName(userId, pair[0], pair[1])) {
					GroceryOkPair row = new GroceryOkPair();
					row.setUserId(userId);
					row.setLeftName(pair[0]);
					row.setRightName(pair[1]);
					okPairs.save(row);
				}
			}
		}
	}

	@Transactional
	public void clearOk(String username) {
		okPairs.deleteByUserId(userId(username));
	}

	@Transactional
	public GroceryImportResponse importPurchases(String username, List<GroceryPurchaseRequest> incoming, boolean skipDuplicates) {
		Long userId = userId(username);
		int added = 0;
		int skipped = 0;
		int invalid = 0;
		for (GroceryPurchaseRequest request : incoming) {
			try {
				GroceryPurchaseRequest clean = normalize(request);
				GroceryItem item = findOrCreateItem(userId, clean.item(), clean.unit());
				if (skipDuplicates && purchases.existsByUserIdAndItem_IdAndPurchaseDateAndPriceAndQtyAndUnit(
						userId, item.getId(), clean.date(), clean.price(), clean.qty(), clean.unit())) {
					skipped++;
					continue;
				}
				savePurchase(userId, null, clean);
				added++;
			}
			catch (RuntimeException ex) {
				invalid++;
			}
		}
		return new GroceryImportResponse(added, skipped, invalid);
	}

	@Transactional
	public void replaceFromBackup(String username, List<GroceryPurchaseRequest> incoming, List<String> pairs) {
		Long userId = userId(username);
		purchases.findAllForUser(userId).forEach(purchases::delete);
		okPairs.deleteByUserId(userId);
		importPurchases(username, incoming, false);
		if (pairs != null) {
			for (String pair : pairs) {
				String[] parts = pair.split("\\|\\|");
				if (parts.length == 2) {
					markOk(username, List.of(parts[0], parts[1]));
				}
			}
		}
	}

	private GroceryPurchase savePurchase(Long userId, Long id, GroceryPurchaseRequest request) {
		GroceryPurchaseRequest clean = normalize(request);
		GroceryPurchase purchase = id == null
				? new GroceryPurchase()
				: purchases.findByIdAndUserId(id, userId)
						.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Purchase not found"));
		Instant now = Instant.now();
		if (purchase.getCreatedAt() == null) {
			purchase.setCreatedAt(now);
		}
		purchase.setUserId(userId);
		purchase.setItem(findOrCreateItem(userId, clean.item(), clean.unit()));
		purchase.setStore(findOrCreateStore(userId, clean.store()));
		purchase.setPrice(clean.price().setScale(2, RoundingMode.HALF_UP));
		purchase.setQty(clean.qty());
		purchase.setUnit(clean.unit());
		purchase.setPurchaseDate(clean.date());
		purchase.setUpdatedAt(now);
		return purchases.save(purchase);
	}

	private GroceryPurchaseRequest normalize(GroceryPurchaseRequest request) {
		if (request.item() == null || request.item().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Item is required");
		}
		if (request.price() == null || request.price().compareTo(BigDecimal.ZERO) < 0) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Price must be zero or more");
		}
		if (request.qty() == null || request.qty().compareTo(BigDecimal.ZERO) <= 0) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Quantity must be more than zero");
		}
		if (request.date() == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Date is required");
		}
		String unit = UNIT_ALIASES.getOrDefault(
				request.unit() == null ? "kg" : request.unit().trim().toLowerCase(Locale.ROOT),
				"kg");
		return new GroceryPurchaseRequest(
				request.item().trim().replaceAll("\\s+", " "),
				request.price(),
				request.qty(),
				unit,
				request.date(),
				request.store() == null ? "" : request.store().trim().replaceAll("\\s+", " "));
	}

	private GroceryItem findOrCreateItem(Long userId, String name, String unit) {
		return items.findByUserIdAndNameIgnoreCase(userId, name).orElseGet(() -> {
			GroceryItem item = new GroceryItem();
			item.setUserId(userId);
			item.setName(name);
			item.setDefaultUnit(unit);
			return items.save(item);
		});
	}

	private GroceryStore findOrCreateStore(Long userId, String name) {
		if (name == null || name.isBlank()) {
			return null;
		}
		return stores.findByUserIdAndNameIgnoreCase(userId, name).orElseGet(() -> {
			GroceryStore store = new GroceryStore();
			store.setUserId(userId);
			store.setName(name);
			return stores.save(store);
		});
	}

	private List<GroceryPurchase> all(String username) {
		return purchases.findAllForUser(userId(username));
	}

	private Long userId(String username) {
		return users.requireByUsername(username).getId();
	}

	private List<String> itemNames(List<GroceryPurchase> rows) {
		return rows.stream()
				.map(row -> row.getItem().getName())
				.distinct()
				.sorted(String.CASE_INSENSITIVE_ORDER)
				.toList();
	}

	private BigDecimal total(List<GroceryPurchase> rows) {
		return rows.stream().map(GroceryPurchase::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	private BigDecimal perUnit(GroceryPurchase purchase) {
		BigDecimal qty = purchase.getQty() == null || purchase.getQty().compareTo(BigDecimal.ZERO) == 0
				? BigDecimal.ONE
				: purchase.getQty();
		return purchase.getPrice().divide(qty, 2, RoundingMode.HALF_UP);
	}

	private String qtyLabel(GroceryPurchase purchase) {
		BigDecimal qty = purchase.getQty().stripTrailingZeros();
		return qty.toPlainString() + " " + purchase.getUnit();
	}

	private String statusOf(List<GroceryPurchase> todays, List<GroceryPurchase> before) {
		if (before.isEmpty()) {
			return "new";
		}
		BigDecimal diff = perUnit(todays.get(todays.size() - 1)).subtract(perUnit(before.get(before.size() - 1)));
		if (diff.abs().compareTo(new BigDecimal("0.005")) < 0) {
			return "same";
		}
		return diff.compareTo(BigDecimal.ZERO) > 0 ? "up" : "down";
	}

	private String changeText(List<GroceryPurchase> history, LocalDate date, boolean unit) {
		List<GroceryPurchase> before = history.stream().filter(row -> row.getPurchaseDate().isBefore(date)).toList();
		if (before.isEmpty()) {
			return "First time bought";
		}
		GroceryPurchase last = before.get(before.size() - 1);
		List<GroceryPurchase> todays = history.stream().filter(row -> row.getPurchaseDate().equals(date)).toList();
		GroceryPurchase today = todays.get(todays.size() - 1);
		BigDecimal current = unit ? perUnit(today) : today.getPrice();
		BigDecimal previous = unit ? perUnit(last) : last.getPrice();
		BigDecimal diff = current.subtract(previous);
		if (diff.abs().compareTo(new BigDecimal("0.005")) < 0) {
			return "Same as " + last.getPurchaseDate();
		}
		return (diff.compareTo(BigDecimal.ZERO) > 0 ? "up " : "down ") + money(diff.abs()) + " vs " + last.getPurchaseDate();
	}

	private String money(BigDecimal value) {
		return "₹" + value.setScale(2, RoundingMode.HALF_UP).toPlainString();
	}

	private boolean similarNames(String a, String b) {
		String x = squash(a);
		String y = squash(b);
		if (x.isEmpty() || y.isEmpty()) {
			return false;
		}
		if (x.equals(y)) {
			return true;
		}
		if (Math.min(x.length(), y.length()) >= 5 && (x.contains(y) || y.contains(x))) {
			return true;
		}
		return 1 - (double) levenshtein(x, y) / Math.max(x.length(), y.length()) >= 0.8;
	}

	private String squash(String value) {
		return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
	}

	private int levenshtein(String a, String b) {
		int[] prev = new int[b.length() + 1];
		for (int j = 0; j <= b.length(); j++) {
			prev[j] = j;
		}
		for (int i = 1; i <= a.length(); i++) {
			int[] cur = new int[b.length() + 1];
			cur[0] = i;
			for (int j = 1; j <= b.length(); j++) {
				cur[j] = Math.min(Math.min(prev[j] + 1, cur[j - 1] + 1), prev[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
			}
			prev = cur;
		}
		return prev[b.length()];
	}

	private int find(int[] parent, int i) {
		return parent[i] == i ? i : (parent[i] = find(parent, parent[i]));
	}

	private String pairKey(String a, String b) {
		String[] pair = orderedPair(a, b);
		return pair[0] + "||" + pair[1];
	}

	private String[] orderedPair(String a, String b) {
		String left = a.toLowerCase(Locale.ROOT);
		String right = b.toLowerCase(Locale.ROOT);
		return left.compareTo(right) <= 0 ? new String[] { left, right } : new String[] { right, left };
	}
}
