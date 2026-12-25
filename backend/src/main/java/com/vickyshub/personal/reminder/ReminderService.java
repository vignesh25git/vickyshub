package com.vickyshub.personal.reminder;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.personal.common.PersonalApply;
import com.vickyshub.personal.common.PersonalStore;

@Service
public class ReminderService {

	private final PersonalStore store;
	private final PersonalApply apply;

	public ReminderService(PersonalStore store, PersonalApply apply) {
		this.store = store;
		this.apply = apply;
	}

	public List<ReminderDto> list(String username) {
		return store.document(username).reminders();
	}

	@Transactional
	public ReminderDto create(String username, ReminderDto dto) {
		Reminder row = new Reminder();
		row.setUserId(store.userId(username));
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.reminder(row, dto);
		return store.mapper().toReminder(store.reminders.save(row));
	}

	@Transactional
	public ReminderDto update(String username, String code, ReminderDto dto) {
		Reminder row = store.reminders.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Reminder"));
		apply.reminder(row, dto);
		return store.mapper().toReminder(store.reminders.save(row));
	}

	@Transactional
	public void delete(String username, String code) {
		store.reminders.delete(store.reminders.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Reminder")));
	}
}
