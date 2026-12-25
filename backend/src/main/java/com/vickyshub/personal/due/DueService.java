package com.vickyshub.personal.due;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.personal.common.PersonalApply;
import com.vickyshub.personal.common.PersonalStore;

@Service
public class DueService {

	private final PersonalStore store;
	private final PersonalApply apply;

	public DueService(PersonalStore store, PersonalApply apply) {
		this.store = store;
		this.apply = apply;
	}

	public List<DueDto> list(String username) {
		return store.document(username).dues();
	}

	@Transactional
	public DueDto create(String username, DueDto dto) {
		Due row = new Due();
		row.setUserId(store.userId(username));
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.due(row, dto);
		return store.mapper().toDue(store.dues.save(row));
	}

	@Transactional
	public DueDto update(String username, String code, DueDto dto) {
		Due row = store.dues.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Due"));
		apply.due(row, dto);
		return store.mapper().toDue(store.dues.save(row));
	}

	@Transactional
	public void delete(String username, String code) {
		store.dues.delete(store.dues.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Due")));
	}
}
