package com.vickyshub.personal.utility;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.personal.common.PersonalApply;
import com.vickyshub.personal.common.PersonalStore;

@Service
public class UtilityService {

	private final PersonalStore store;
	private final PersonalApply apply;

	public UtilityService(PersonalStore store, PersonalApply apply) {
		this.store = store;
		this.apply = apply;
	}

	public List<UtilityDto> list(String username) {
		return store.document(username).utilities();
	}

	@Transactional
	public UtilityDto create(String username, UtilityDto dto) {
		Long userId = store.userId(username);
		UtilityBill row = new UtilityBill();
		row.setUserId(userId);
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.utility(row, dto, userId);
		UtilityBill saved = store.utilities.save(row);
		return store.mapper().toUtility(saved, store.utilFamilyCode(saved.getFamilyId(), saved.getCode()), "current");
	}

	@Transactional
	public UtilityDto update(String username, String code, UtilityDto dto) {
		Long userId = store.userId(username);
		UtilityBill row = store.utilities.findByUserIdAndCode(userId, code).orElseThrow(() -> store.missing("Utility bill"));
		apply.utility(row, dto, userId);
		UtilityBill saved = store.utilities.save(row);
		return store.mapper().toUtility(saved, store.utilFamilyCode(saved.getFamilyId(), saved.getCode()), "current");
	}

	@Transactional
	public void delete(String username, String code) {
		Long userId = store.userId(username);
		UtilityBill row = store.utilities.findByUserIdAndCode(userId, code).orElseThrow(() -> store.missing("Utility bill"));
		Long familyId = row.getFamilyId();
		store.utilities.delete(row);
		store.entityManager().flush();
		if (store.utilities.findByUserIdOrderByIdDesc(userId).stream().noneMatch(item -> familyId.equals(item.getFamilyId()))) {
			store.utilityFamilies.findById(familyId).ifPresent(store.utilityFamilies::delete);
		}
	}
}
