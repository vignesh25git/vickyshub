package com.vickyshub.personal.tax;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.personal.common.PersonalApply;
import com.vickyshub.personal.common.PersonalStore;

@Service
public class PersonalTaxService {

	private final PersonalStore store;
	private final PersonalApply apply;

	public PersonalTaxService(PersonalStore store, PersonalApply apply) {
		this.store = store;
		this.apply = apply;
	}

	public List<TaxDto> list(String username) {
		return store.document(username).taxes();
	}

	@Transactional
	public TaxDto create(String username, TaxDto dto) {
		Long userId = store.userId(username);
		TaxPayment row = new TaxPayment();
		row.setUserId(userId);
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.tax(row, dto, userId);
		TaxPayment saved = store.taxes.save(row);
		return store.mapper().toTax(saved, store.taxFamilyCode(saved.getFamilyId(), saved.getCode()), true);
	}

	@Transactional
	public TaxDto update(String username, String code, TaxDto dto) {
		Long userId = store.userId(username);
		TaxPayment row = store.taxes.findByUserIdAndCode(userId, code).orElseThrow(() -> store.missing("Tax payment"));
		apply.tax(row, dto, userId);
		TaxPayment saved = store.taxes.save(row);
		return store.mapper().toTax(saved, store.taxFamilyCode(saved.getFamilyId(), saved.getCode()), true);
	}

	@Transactional
	public void delete(String username, String code) {
		Long userId = store.userId(username);
		TaxPayment row = store.taxes.findByUserIdAndCode(userId, code).orElseThrow(() -> store.missing("Tax payment"));
		Long familyId = row.getFamilyId();
		store.taxes.delete(row);
		store.entityManager().flush();
		if (store.taxes.findByUserIdOrderByIdDesc(userId).stream().noneMatch(item -> familyId.equals(item.getFamilyId()))) {
			store.taxFamilies.findById(familyId).ifPresent(store.taxFamilies::delete);
		}
	}
}
