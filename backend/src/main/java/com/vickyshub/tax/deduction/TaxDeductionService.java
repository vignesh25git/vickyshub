package com.vickyshub.tax.deduction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.tax.common.TaxStore;
import com.vickyshub.tax.year.TaxYear;
import com.vickyshub.tax.year.TaxYearDto;
import com.vickyshub.tax.year.TaxYearService;

@Service
public class TaxDeductionService {

	private final TaxStore store;
	private final TaxYearService years;

	public TaxDeductionService(TaxStore store, TaxYearService years) {
		this.store = store;
		this.years = years;
	}

	public TaxDeductionsViewDto deductions(String username, String fy) {
		TaxYearDto year = years.year(username, fy);
		return new TaxDeductionsViewDto(year.c80(), year.via(), year.ccd());
	}

	@Transactional
	public TaxDeductionDto saveDeduction(String username, String fy, String section, String key, TaxDeductionDto dto) {
		TaxYear year = store.requireYear(username, fy);
		TaxDeduction row = store.deductions.findByYearIdAndSectionAndItemKey(year.getId(), section, key).orElseGet(TaxDeduction::new);
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		row.setSection(section);
		row.setItemKey(key);
		row.setAmountA(store.mapper.money(dto == null ? null : dto.a()));
		row.setAmountD(store.mapper.money(dto == null ? null : dto.d()));
		row.setAmountPe(store.mapper.money(dto == null ? null : dto.pe()));
		store.deductions.save(row);
		boolean pe = !"c80".equals(section);
		return new TaxDeductionDto(row.getAmountA(), row.getAmountD(), pe ? row.getAmountPe() : null);
	}
}
