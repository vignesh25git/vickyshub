package com.vickyshub.tax.sale;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.tax.common.TaxStore;
import com.vickyshub.tax.year.TaxYear;
import com.vickyshub.tax.year.TaxYearService;

@Service
public class TaxSaleService {

	private final TaxStore store;
	private final TaxYearService years;

	public TaxSaleService(TaxStore store, TaxYearService years) {
		this.store = store;
		this.years = years;
	}

	public List<TaxSaleDto> sales(String username, String fy) {
		return years.year(username, fy).sales();
	}

	@Transactional
	public TaxSaleDto createSale(String username, String fy, TaxSaleDto dto) {
		TaxYear year = store.requireYear(username, fy);
		TaxSale row = new TaxSale();
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		applySale(row, dto);
		return store.mapper.sale(store.sales.save(row));
	}

	@Transactional
	public TaxSaleDto updateSale(String username, Long id, TaxSaleDto dto) {
		TaxSale row = store.sales.findByUserIdAndId(store.userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sale not found"));
		applySale(row, dto);
		return store.mapper.sale(store.sales.save(row));
	}

	@Transactional
	public void deleteSale(String username, Long id) {
		TaxSale row = store.sales.findByUserIdAndId(store.userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sale not found"));
		store.sales.delete(row);
	}

	void applySale(TaxSale row, TaxSaleDto dto) {
		TaxSaleDto src = dto == null ? new TaxSaleDto(null, "", "", "", "", null, null, null, "") : dto;
		row.setLotCode(src.lotId());
		row.setBuyDate(store.mapper.date(src.buyDate()));
		row.setSaleDate(store.mapper.date(src.date()));
		row.setName(src.name());
		row.setQty(store.mapper.money(src.qty()));
		row.setSaleAmount(store.mapper.money(src.sale()));
		row.setCost(store.mapper.money(src.cost()));
		row.setKind(src.kind());
	}
}
