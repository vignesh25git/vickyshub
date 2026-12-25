package com.vickyshub.health.inventory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.health.common.HealthStore;

@Service
public class InventoryService {

	private final HealthStore store;

	public InventoryService(HealthStore store) {
		this.store = store;
	}

	public List<InventoryDto> list(String username) {
		return store.inventoryDtos(store.userId(username));
	}

	@Transactional
	public InventoryDto create(String username, InventoryDto dto) {
		if (dto == null || dto.med() == null || dto.med().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Inventory medicine name is required");
		}
		InventoryItem row = new InventoryItem();
		row.setUserId(store.userId(username));
		row.setCode(store.mapper().code(dto.id()));
		store.mapper().applyInventory(row, dto);
		store.inventory().save(row);
		return list(username).stream().filter(item -> item.id().equals(row.getCode())).findFirst().orElseThrow();
	}

	@Transactional
	public InventoryDto update(String username, String code, InventoryDto dto) {
		if (dto == null || dto.med() == null || dto.med().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Inventory medicine name is required");
		}
		InventoryItem row = store.inventory().findByUserIdAndCode(store.userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Inventory item not found"));
		store.mapper().applyInventory(row, dto);
		store.inventory().save(row);
		return list(username).stream().filter(item -> item.id().equals(row.getCode())).findFirst().orElseThrow();
	}

	@Transactional
	public InventoryDto adjust(String username, String code, BigDecimal delta) {
		InventoryItem row = store.inventory().findByUserIdAndCode(store.userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Inventory item not found"));
		BigDecimal next = row.getQty().add(delta).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
		row.setQty(next);
		row.setLastUpdated(Instant.now());
		store.inventory().save(row);
		return list(username).stream().filter(item -> item.id().equals(row.getCode())).findFirst().orElseThrow();
	}

	@Transactional
	public void delete(String username, String code) {
		InventoryItem row = store.inventory().findByUserIdAndCode(store.userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Inventory item not found"));
		store.inventory().delete(row);
	}

	@Transactional
	public List<InventoryDto> replace(String username, List<InventoryDto> list) {
		store.inventory().deleteByUserId(store.userId(username));
		if (list != null) {
			for (InventoryDto dto : list) {
				if (dto == null || dto.med() == null || dto.med().isBlank()) {
					continue;
				}
				create(username, dto);
			}
		}
		return list(username);
	}
}
