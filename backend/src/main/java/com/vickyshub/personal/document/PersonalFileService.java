package com.vickyshub.personal.document;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.personal.common.PersonalApply;
import com.vickyshub.personal.common.PersonalStore;

@Service
public class PersonalFileService {

	private final PersonalStore store;
	private final PersonalApply apply;

	public PersonalFileService(PersonalStore store, PersonalApply apply) {
		this.store = store;
		this.apply = apply;
	}

	public List<PersonalFileDto> list(String username) {
		return store.document(username).documents();
	}

	@Transactional
	public PersonalFileDto create(String username, PersonalFileDto dto) {
		PersonalDocument row = new PersonalDocument();
		row.setUserId(store.userId(username));
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.file(row, dto);
		return store.mapper().toFile(store.documents.save(row));
	}

	@Transactional
	public PersonalFileDto update(String username, String code, PersonalFileDto dto) {
		PersonalDocument row = store.documents.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Document"));
		apply.file(row, dto);
		return store.mapper().toFile(store.documents.save(row));
	}

	@Transactional
	public void delete(String username, String code) {
		store.documents.delete(store.documents.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Document")));
	}
}
