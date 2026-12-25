package com.vickyshub.grocery.correction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.grocery.common.GroceryUsers;
import com.vickyshub.grocery.item.Item;
import com.vickyshub.grocery.item.ItemRepository;
import com.vickyshub.grocery.purchase.Purchase;
import com.vickyshub.grocery.purchase.PurchaseMapper;
import com.vickyshub.grocery.purchase.PurchaseRepository;
import com.vickyshub.grocery.purchase.PurchaseResponse;

@Service
public class CorrectionService {

	private final GroceryUsers users;
	private final PurchaseRepository purchases;
	private final ItemRepository items;
	private final CorrectionRepository pairs;
	private final PurchaseMapper mapper;
	private final ItemNameMatcher matcher;

	public CorrectionService(
			GroceryUsers users,
			PurchaseRepository purchases,
			ItemRepository items,
			CorrectionRepository pairs,
			PurchaseMapper mapper,
			ItemNameMatcher matcher) {
		this.users = users;
		this.purchases = purchases;
		this.items = items;
		this.pairs = pairs;
		this.mapper = mapper;
		this.matcher = matcher;
	}

	@Transactional(readOnly = true)
	public List<String> okPairKeys(String username) {
		Long userId = users.idOf(username);
		List<String> keys = new ArrayList<>();
		for (CorrectionPair pair : pairs.findByUserId(userId)) {
			keys.add(pairKey(pair.getLeftItem().getName(), pair.getRightItem().getName()));
		}
		return keys;
	}

	public CorrectionResponse list(String username) {
		Long userId = users.idOf(username);
		List<Purchase> rows = purchases.findAllForUser(userId);
		List<String> names = rows.stream()
				.map(row -> row.getItem().getName())
				.distinct()
				.sorted(String.CASE_INSENSITIVE_ORDER)
				.toList();
		Set<String> ok = new HashSet<>();
		for (CorrectionPair pair : pairs.findByUserId(userId)) {
			ok.add(pairKey(pair.getLeftItem().getName(), pair.getRightItem().getName()));
		}
		int[] parent = new int[names.size()];
		for (int i = 0; i < parent.length; i++) {
			parent[i] = i;
		}
		int dismissed = 0;
		for (int i = 0; i < names.size(); i++) {
			for (int j = i + 1; j < names.size(); j++) {
				if (!matcher.similarNames(names.get(i), names.get(j))) {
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
		List<CorrectionResponse.Group> open = buckets.values().stream()
				.filter(group -> group.size() > 1)
				.map(group -> new CorrectionResponse.Group(group.stream().map(name -> {
					List<PurchaseResponse> itemRows = rows.stream()
							.filter(row -> row.getItem().getName().equalsIgnoreCase(name))
							.sorted(Comparator.comparing(Purchase::getPurchaseDate).reversed()
									.thenComparing(Purchase::getId).reversed())
							.map(mapper::toResponse)
							.toList();
					return new CorrectionResponse.NameInfo(name, itemRows.size(), itemRows);
				}).toList()))
				.toList();
		return new CorrectionResponse(open, dismissed);
	}

	@Transactional
	public void markOk(String username, List<String> names) {
		markOkForUser(users.idOf(username), names);
	}

	@Transactional
	public void markOkForUser(Long userId, List<String> names) {
		if (names == null || names.size() < 2) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Pick at least two item names");
		}
		for (int i = 0; i < names.size(); i++) {
			for (int j = i + 1; j < names.size(); j++) {
				Item left = items.findByUserIdAndNameIgnoreCase(userId, names.get(i))
						.orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Unknown item name"));
				Item right = items.findByUserIdAndNameIgnoreCase(userId, names.get(j))
						.orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Unknown item name"));
				savePair(userId, left, right);
			}
		}
	}

	@Transactional
	public void savePair(Long userId, Item first, Item second) {
		if (first.getId().equals(second.getId())) {
			return;
		}
		Item left = first.getId() < second.getId() ? first : second;
		Item right = first.getId() < second.getId() ? second : first;
		if (!pairs.existsByUserIdAndLeftItem_IdAndRightItem_Id(userId, left.getId(), right.getId())) {
			CorrectionPair row = new CorrectionPair();
			row.setUserId(userId);
			row.setLeftItem(left);
			row.setRightItem(right);
			pairs.save(row);
		}
	}

	@Transactional
	public void clearOk(String username) {
		pairs.deleteByUserId(users.idOf(username));
	}

	@Transactional
	public void clearForUser(Long userId) {
		pairs.deleteByUserId(userId);
	}

	@Transactional
	public void deleteForItem(Long userId, Long itemId) {
		pairs.deleteForItem(userId, itemId);
	}

	private String pairKey(String a, String b) {
		String left = a.toLowerCase();
		String right = b.toLowerCase();
		return left.compareTo(right) <= 0 ? left + "||" + right : right + "||" + left;
	}

	private int find(int[] parent, int i) {
		return parent[i] == i ? i : (parent[i] = find(parent, parent[i]));
	}
}
