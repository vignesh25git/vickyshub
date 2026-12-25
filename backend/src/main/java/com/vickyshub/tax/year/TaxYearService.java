package com.vickyshub.tax.year;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.tax.common.TaxStore;

@Service
public class TaxYearService {

	private final TaxStore store;

	public TaxYearService(TaxStore store) {
		this.store = store;
	}

	public TaxYearDto year(String username, String fy) {
		TaxYearDto year = store.document(username).years().get(fy);
		return year == null ? emptyYear() : year;
	}

	@Transactional
	public TaxYearDto saveYear(String username, String fy, TaxYearDto dto) {
		Long userId = store.userId(username);
		TaxYear year = store.years.findByUserIdAndFyKey(userId, fy).orElseGet(TaxYear::new);
		year.setUserId(userId);
		year.setFyKey(fy);
		applyYear(year, dto);
		store.years.save(year);
		return year(username, fy);
	}

	@Transactional
	public void deleteYear(String username, String fy) {
		if (List.of("2024-25", "2025-26", "2026-27", "2027-28").contains(fy)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Built-in years cannot be deleted");
		}
		Long userId = store.userId(username);
		store.years.findByUserIdAndFyKey(userId, fy).ifPresent(year -> {
			Long yearId = year.getId();
			store.months.deleteByYearId(yearId);
			store.definitions.deleteByYearId(yearId);
			store.deductions.deleteByYearId(yearId);
			store.properties.deleteByYearId(yearId);
			store.sales.deleteByYearId(yearId);
			store.dividends.deleteByYearId(yearId);
			store.advances.deleteByYearId(yearId);
			store.otherIncome.deleteByYearId(yearId);
			store.years.delete(year);
		});
		store.rules.deleteByUserIdAndFyKey(userId, fy);
	}

	void applyYear(TaxYear year, TaxYearDto dto) {
		TaxYearDto src = dto == null ? emptyYear() : dto;
		year.setRegime(store.or(src.regime(), "new"));
		year.setEmployer(store.or(src.employer(), "Employer"));
		year.setMetro(Boolean.TRUE.equals(src.metro()));
		year.setFoodAddToGross(Boolean.TRUE.equals(src.foodAddToGross()));
		year.setPtDeduct(src.ptDeduct() == null || src.ptDeduct());
		year.setActualTill(src.actualTill());
		year.setTakeHomeMonth(src.takeHomeMonth() == null ? 0 : src.takeHomeMonth());
		TaxExtraDto extra = src.extra() == null
				? new TaxExtraDto(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
				: src.extra();
		year.setRentPaid(store.mapper.money(extra.rentPaid()));
		year.setEduLoan(store.mapper.money(extra.eduLoan()));
		year.setDonation(store.mapper.money(extra.donation()));
		year.setHouseLoanPrev(store.mapper.money(extra.houseLoanPrev()));
		year.setProfTax(store.mapper.money(extra.profTax()));
		year.setEarnCols(store.mapper.json(src.earnCols()));
		year.setPropsSeeded(Boolean.TRUE.equals(src.propsSeeded()));
		year.setNewSlabs(store.mapper.json(src.newSlabs()));
		year.setOldSlabs(store.mapper.json(src.oldSlabs()));
		year.setStdNew(src.stdNew());
		year.setStdOld(src.stdOld());
		year.setFoodCap(src.foodCap());
		year.setFoodNew(src.foodNew());
	}

	TaxYearDto emptyYear() {
		return new TaxYearDto("new", "", false, false, true, null, 0, false,
				new TaxExtraDto(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
				Map.of(), List.of(), Map.of(), Map.of(), Map.of(), Map.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
				null, null, null, null, null, null);
	}
}
