package com.vickyshub.grocery.purchase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.grocery.common.GroceryUsers;
import com.vickyshub.grocery.correction.CorrectionService;
import com.vickyshub.grocery.correction.ItemNameMatcher;
import com.vickyshub.grocery.item.Item;
import com.vickyshub.grocery.item.ItemRepository;
import com.vickyshub.grocery.item.ItemService;
import com.vickyshub.grocery.store.Store;
import com.vickyshub.grocery.store.StoreRepository;
import com.vickyshub.grocery.store.StoreService;
import com.vickyshub.grocery.unit.UnitNormalizer;

@Service
public class PurchaseService {

	private final GroceryUsers users;
	private final PurchaseRepository purchases;
	private final ItemRepository items;
	private final StoreRepository stores;
	private final ItemService itemService;
	private final StoreService storeService;
	private final PurchaseMapper mapper;
	private final UnitNormalizer units;
	private final ItemNameMatcher names;
	private final CorrectionService corrections;

	public PurchaseService(
			GroceryUsers users,
			PurchaseRepository purchases,
			ItemRepository items,
			StoreRepository stores,
			ItemService itemService,
			StoreService storeService,
			PurchaseMapper mapper,
			UnitNormalizer units,
			ItemNameMatcher names,
			CorrectionService corrections) {
		this.users = users;
		this.purchases = purchases;
		this.items = items;
		this.stores = stores;
		this.itemService = itemService;
		this.storeService = storeService;
		this.mapper = mapper;
		this.units = units;
		this.names = names;
		this.corrections = corrections;
	}

	public PurchaseListResponse list(String username, LocalDate date) {
		Long userId = users.idOf(username);
		List<Purchase> rows = date == null ? purchases.findAllForUser(userId) : purchases.findForUserOnDate(userId, date);
		List<Purchase> allRows = date == null ? rows : purchases.findAllForUser(userId);
		List<String> dates = allRows.stream().map(row -> row.getPurchaseDate().toString()).distinct().toList();
		return new PurchaseListResponse(
				rows.stream().map(mapper::toResponse).toList(),
				dates,
				rows.size(),
				(int) rows.stream().map(row -> row.getItem().getName().toLowerCase()).distinct().count(),
				rows.stream().map(Purchase::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add),
				allRows.isEmpty());
	}

	public PurchaseRequest validate(PurchaseRequest request) {
		if (request == null) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Purchase is required");
		}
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
		String unit = units.requireKnown(request.unit());
		return new PurchaseRequest(
				names.normalizeName(request.item()),
				request.price(),
				request.qty(),
				unit,
				request.date(),
				request.store() == null ? "" : names.normalizeName(request.store()));
	}

	@Transactional
	public PurchaseResponse create(String username, PurchaseRequest request) {
		return mapper.toResponse(save(users.idOf(username), null, request));
	}

	@Transactional
	public PurchaseResponse update(String username, Long id, PurchaseRequest request) {
		return mapper.toResponse(save(users.idOf(username), id, request));
	}

	@Transactional
	public Purchase saveForUser(Long userId, PurchaseRequest request) {
		return save(userId, null, request);
	}

	@Transactional
	public void delete(String username, Long id) {
		Purchase purchase = purchases.findByIdAndUserId(id, users.idOf(username))
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Purchase not found"));
		Item item = purchase.getItem();
		Store store = purchase.getStore();
		purchases.delete(purchase);
		purchases.flush();
		if (item != null && !purchases.existsByItem_Id(item.getId())) {
			corrections.deleteForItem(purchase.getUserId(), item.getId());
			items.delete(item);
		}
		if (store != null && !purchases.existsByStore_Id(store.getId())) {
			stores.delete(store);
		}
	}

	@Transactional
	public void deleteAllForUser(Long userId) {
		corrections.clearForUser(userId);
		purchases.findAllForUser(userId).forEach(purchases::delete);
		purchases.flush();
		items.findByUserIdOrderByNameAsc(userId).forEach(items::delete);
		stores.findByUserId(userId).forEach(stores::delete);
	}

	public boolean duplicate(Long userId, PurchaseRequest clean) {
		return items.findByUserIdAndNameIgnoreCase(userId, clean.item())
				.map(item -> purchases.existsByUserIdAndItem_IdAndPurchaseDateAndPriceAndQtyAndUnit(
						userId, item.getId(), clean.date(), clean.price().setScale(2, RoundingMode.HALF_UP), clean.qty(), clean.unit()))
				.orElse(false);
	}

	private Purchase save(Long userId, Long id, PurchaseRequest request) {
		PurchaseRequest clean = validate(request);
		Purchase purchase = id == null
				? new Purchase()
				: purchases.findByIdAndUserId(id, userId)
						.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Purchase not found"));
		Instant now = Instant.now();
		if (purchase.getCreatedAt() == null) {
			purchase.setCreatedAt(now);
		}
		purchase.setUserId(userId);
		purchase.setItem(itemService.findOrCreate(userId, clean.item(), clean.unit()));
		purchase.setStore(storeService.findOrCreate(userId, clean.store()));
		purchase.setPrice(clean.price().setScale(2, RoundingMode.HALF_UP));
		purchase.setQty(clean.qty());
		purchase.setUnit(clean.unit());
		purchase.setUnitCode(clean.unit());
		purchase.setPurchaseDate(clean.date());
		purchase.setUpdatedAt(now);
		return purchases.save(purchase);
	}
}
