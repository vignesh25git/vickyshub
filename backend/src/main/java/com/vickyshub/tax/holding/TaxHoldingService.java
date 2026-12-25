package com.vickyshub.tax.holding;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.tax.common.TaxStore;

@Service
public class TaxHoldingService {

	private final TaxStore store;

	public TaxHoldingService(TaxStore store) {
		this.store = store;
	}

	public List<TaxHoldingDto> holdings(String username) {
		return store.document(username).holdings();
	}

	@Transactional
	public TaxHoldingDto createHolding(String username, TaxHoldingDto dto) {
		Long userId = store.userId(username);
		TaxHolding row = new TaxHolding();
		row.setUserId(userId);
		applyHolding(row, dto, true);
		return store.mapper.holding(store.holdings.save(row));
	}

	@Transactional
	public TaxHoldingDto updateHolding(String username, String code, TaxHoldingDto dto) {
		TaxHolding row = store.holdings.findByUserIdAndCode(store.userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Holding not found"));
		applyHolding(row, dto, false);
		return store.mapper.holding(store.holdings.save(row));
	}

	@Transactional
	public void deleteHolding(String username, String code) {
		TaxHolding row = store.holdings.findByUserIdAndCode(store.userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Holding not found"));
		store.holdings.delete(row);
	}

	void applyHolding(TaxHolding row, TaxHoldingDto dto, boolean creating) {
		TaxHoldingDto src = dto == null ? new TaxHoldingDto(null, "", "Holding", "", null, null, null, null) : dto;
		if (creating) {
			row.setCode(store.or(src.id(), Long.toString(System.nanoTime(), 36)));
		}
		row.setHoldType(src.type());
		row.setName(store.or(src.name(), "Holding"));
		row.setBuyDate(store.mapper.date(src.date()));
		row.setQty(store.mapper.money(src.qty()));
		row.setPrice(store.mapper.money(src.price()));
		row.setCharges(store.mapper.money(src.charges()));
		row.setFmv(store.mapper.money(src.fmv()));
	}
}
