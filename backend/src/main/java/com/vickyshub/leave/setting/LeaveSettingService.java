package com.vickyshub.leave.setting;

import com.vickyshub.leave.common.LeaveMapper;
import com.vickyshub.leave.common.LeaveStore;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaveSettingService {

	private final LeaveStore store;
	private final SettingRepository settings;
	private final LeaveMapper mapper;

	public LeaveSettingService(LeaveStore store, SettingRepository settings, LeaveMapper mapper) {
		this.store = store;
		this.settings = settings;
		this.mapper = mapper;
	}

	public SettingsDto settings(String username) {
		return store.document(username).settings();
	}

	@Transactional
	public SettingsDto save(String username, SettingsDto request) {
		Long userId = store.userId(username);
		Setting row = settings.findById(userId).orElseGet(() -> store.defaults(userId));
		store.applySettings(row, request);
		settings.save(row);
		return mapper.toSettings(row);
	}

	@Transactional
	public void saveNote(String username, String date, String note) {
		Long userId = store.userId(username);
		String text = note == null ? "" : note.trim();
		store.note(userId, LocalDate.parse(date), text);
	}
}
