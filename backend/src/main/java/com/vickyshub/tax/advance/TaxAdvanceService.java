package com.vickyshub.tax.advance;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.tax.common.TaxStore;
import com.vickyshub.tax.year.TaxYear;
import com.vickyshub.tax.year.TaxYearService;

@Service
public class TaxAdvanceService {

	private final TaxStore store;
	private final TaxYearService years;

	public TaxAdvanceService(TaxStore store, TaxYearService years) {
		this.store = store;
		this.years = years;
	}

	public List<TaxAdvanceDto> advance(String username, String fy) {
		return years.year(username, fy).advance();
	}

	@Transactional
	public TaxAdvanceDto createAdvance(String username, String fy, TaxAdvanceDto dto) {
		TaxYear year = store.requireYear(username, fy);
		TaxAdvancePayment row = new TaxAdvancePayment();
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		row.setSortOrder(store.advances.findByYearIdOrderBySortOrderAsc(year.getId()).size());
		applyAdvance(row, dto);
		return store.mapper.advance(store.advances.save(row));
	}

	@Transactional
	public TaxAdvanceDto updateAdvance(String username, Long id, TaxAdvanceDto dto) {
		TaxAdvancePayment row = store.advances.findByUserIdAndId(store.userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Advance tax not found"));
		applyAdvance(row, dto);
		return store.mapper.advance(store.advances.save(row));
	}

	@Transactional
	public void deleteAdvance(String username, Long id) {
		TaxAdvancePayment row = store.advances.findByUserIdAndId(store.userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Advance tax not found"));
		store.advances.delete(row);
	}

	void applyAdvance(TaxAdvancePayment row, TaxAdvanceDto dto) {
		row.setDueLabel(store.or(dto == null ? null : dto.due(), "Advance"));
		row.setAmount(store.mapper.money(dto == null ? null : dto.amount()));
		row.setNote(dto == null ? null : dto.note());
	}
}
