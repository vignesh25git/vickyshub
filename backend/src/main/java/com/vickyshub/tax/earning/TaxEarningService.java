package com.vickyshub.tax.earning;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.tax.common.TaxStore;
import com.vickyshub.tax.year.TaxYear;
import com.vickyshub.tax.year.TaxYearService;

@Service
public class TaxEarningService {

	private final TaxStore store;
	private final TaxYearService years;

	public TaxEarningService(TaxStore store, TaxYearService years) {
		this.store = store;
		this.years = years;
	}

	public List<TaxMonthDto> earnings(String username, String fy) {
		return years.year(username, fy).months();
	}

	@Transactional
	public TaxMonthDto saveMonth(String username, String fy, int index, TaxMonthDto dto) {
		TaxYear year = store.requireYear(username, fy);
		TaxMonthEarning row = store.months.findByYearIdAndMonthIndex(year.getId(), index).orElseGet(TaxMonthEarning::new);
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		row.setMonthIndex(index);
		applyMonth(row, dto);
		store.months.save(row);
		return store.mapper.month(row);
	}

	void applyMonth(TaxMonthEarning row, TaxMonthDto dto) {
		TaxMonthDto src = dto == null ? new TaxMonthDto(null, null, null, null, null, null, null, null, null, null, null, null, null, null) : dto;
		row.setBasic(store.mapper.money(src.basic()));
		row.setHra(store.mapper.money(src.hra()));
		row.setSpecial(store.mapper.money(src.special()));
		row.setConveyance(store.mapper.money(src.conveyance()));
		row.setMedical(store.mapper.money(src.medical()));
		row.setPayout(store.mapper.money(src.payout()));
		row.setArrears(store.mapper.money(src.arrears()));
		row.setFood(store.mapper.money(src.food()));
		row.setPf(store.mapper.money(src.pf()));
		row.setVpf(store.mapper.money(src.vpf()));
		row.setPt(store.mapper.money(src.pt()));
		row.setIt(store.mapper.money(src.it()));
		row.setHraEx(store.mapper.money(src.hraEx()));
		row.setFoodEx(store.mapper.money(src.foodEx()));
	}
}
