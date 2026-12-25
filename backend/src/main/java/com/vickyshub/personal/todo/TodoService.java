package com.vickyshub.personal.todo;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.personal.common.PersonalApply;
import com.vickyshub.personal.common.PersonalStore;

@Service
public class TodoService {

	private final PersonalStore store;
	private final PersonalApply apply;

	public TodoService(PersonalStore store, PersonalApply apply) {
		this.store = store;
		this.apply = apply;
	}

	public List<TodoDto> list(String username) {
		return store.document(username).todos();
	}

	@Transactional
	public TodoDto create(String username, TodoDto dto) {
		Todo row = new Todo();
		row.setUserId(store.userId(username));
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.todo(row, dto);
		return store.mapper().toTodo(store.todos.save(row));
	}

	@Transactional
	public TodoDto update(String username, String code, TodoDto dto) {
		Todo row = store.todos.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Todo"));
		apply.todo(row, dto);
		return store.mapper().toTodo(store.todos.save(row));
	}

	@Transactional
	public void delete(String username, String code) {
		store.todos.delete(store.todos.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Todo")));
	}
}
