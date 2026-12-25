package com.vickyshub.tax.property;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.tax.common.TaxStore;
import com.vickyshub.tax.year.TaxYear;
import com.vickyshub.tax.year.TaxYearService;

@Service
public class TaxPropertyService {

	private final TaxStore store;
	private final TaxYearService years;

	public TaxPropertyService(TaxStore store, TaxYearService years) {
		this.store = store;
		this.years = years;
	}

	public List<TaxPropertyDto> properties(String username, String fy) {
		return years.year(username, fy).props();
	}

	@Transactional
	public TaxPropertyDto createProperty(String username, String fy, TaxPropertyDto dto) {
		TaxYear year = store.requireYear(username, fy);
		TaxProperty row = new TaxProperty();
		row.setUserId(year.getUserId());
		row.setYearId(year.getId());
		applyProperty(row, dto);
		return store.mapper.property(store.properties.save(row));
	}

	@Transactional
	public TaxPropertyDto updateProperty(String username, Long id, TaxPropertyDto dto) {
		TaxProperty row = store.properties.findByUserIdAndId(store.userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Property not found"));
		applyProperty(row, dto);
		return store.mapper.property(store.properties.save(row));
	}

	@Transactional
	public void deleteProperty(String username, Long id) {
		TaxProperty row = store.properties.findByUserIdAndId(store.userId(username), id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Property not found"));
		store.properties.delete(row);
	}

	void applyProperty(TaxProperty row, TaxPropertyDto dto) {
		TaxPropertyDto src = dto == null ? new TaxPropertyDto(null, "Property", "let", null, null, false, null, null, true) : dto;
		row.setName(store.or(src.name(), "Property"));
		row.setPropType(store.or(src.type(), "let"));
		row.setRent(store.mapper.money(src.rent()));
		row.setMuni(store.mapper.money(src.muni()));
		row.setHasLoan(Boolean.TRUE.equals(src.hasLoan()));
		row.setInterest(store.mapper.money(src.interest()));
		row.setPrincipal(store.mapper.money(src.principal()));
		row.setInCalc(src.inCalc() == null || src.inCalc());
	}
}
