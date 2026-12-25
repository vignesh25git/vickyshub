package com.vickyshub.tax.income;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.tax.common.TaxStore;
import com.vickyshub.tax.year.TaxYear;
import com.vickyshub.tax.year.TaxYearService;

@Service
public class TaxOtherIncomeService {

	private final TaxStore store;
	private final TaxYearService years;

	public TaxOtherIncomeService(TaxStore store, TaxYearService years) {
		this.store = store;
		this.years = years;
	}

	public List<TaxOtherIncomeDto> otherIncome(String username, String fy) {
		return years.year(username, fy).otherIncome();
	}

	@Transactional
	public TaxOtherIncomeDto createOther(String username, String fy, TaxOtherIncomeDto dto) {
		TaxYear year = store.requireYear(username, fy);
		TaxOtherIncome row = new TaxOtherIncome();
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		row.setSortOrder(store.otherIncome.findByYearIdOrderBySortOrderAsc(year.getId()).size());
		applyOther(row, dto);
		return store.mapper.other(store.otherIncome.save(row));
	}

	@Transactional
	public TaxOtherIncomeDto updateOther(String username, Long id, TaxOtherIncomeDto dto) {
		TaxOtherIncome row = store.otherIncome.findByUserIdAndId(store.userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Other income not found"));
		applyOther(row, dto);
		return store.mapper.other(store.otherIncome.save(row));
	}

	@Transactional
	public void deleteOther(String username, Long id) {
		TaxOtherIncome row = store.otherIncome.findByUserIdAndId(store.userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Other income not found"));
		store.otherIncome.delete(row);
	}

	void applyOther(TaxOtherIncome row, TaxOtherIncomeDto dto) {
		row.setName(store.or(dto == null ? null : dto.name(), "Other income"));
		row.setAmount(store.mapper.money(dto == null ? null : dto.amount()));
		row.setTta(dto != null && Boolean.TRUE.equals(dto.tta()));
	}
}
