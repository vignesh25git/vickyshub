package com.vickyshub.tax.dividend;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.tax.common.TaxStore;
import com.vickyshub.tax.year.TaxYear;
import com.vickyshub.tax.year.TaxYearService;

@Service
public class TaxDividendService {

	private final TaxStore store;
	private final TaxYearService years;

	public TaxDividendService(TaxStore store, TaxYearService years) {
		this.store = store;
		this.years = years;
	}

	public List<TaxDividendDto> dividends(String username, String fy) {
		return years.year(username, fy).dividends();
	}

	@Transactional
	public TaxDividendDto createDividend(String username, String fy, TaxDividendDto dto) {
		TaxYear year = store.requireYear(username, fy);
		TaxDividend row = new TaxDividend();
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		applyDividend(row, dto);
		return store.mapper.dividend(store.dividends.save(row));
	}

	@Transactional
	public TaxDividendDto updateDividend(String username, Long id, TaxDividendDto dto) {
		TaxDividend row = store.dividends.findByUserIdAndId(store.userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Dividend not found"));
		applyDividend(row, dto);
		return store.mapper.dividend(store.dividends.save(row));
	}

	@Transactional
	public void deleteDividend(String username, Long id) {
		TaxDividend row = store.dividends.findByUserIdAndId(store.userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Dividend not found"));
		store.dividends.delete(row);
	}

	void applyDividend(TaxDividend row, TaxDividendDto dto) {
		row.setSource(dto == null ? null : dto.source());
		row.setAmount(store.mapper.money(dto == null ? null : dto.amount()));
	}
}
