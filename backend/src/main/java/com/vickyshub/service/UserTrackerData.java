package com.vickyshub.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserTrackerData {

	private final JdbcTemplate jdbc;

	public UserTrackerData(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public boolean existsFor(Long userId) {
		return grocery(userId) || leave(userId) || health(userId) || personal(userId) || tax(userId);
	}

	private boolean grocery(Long userId) {
		return count("select count(*) from grocery.purchase where user_id = ?", userId)
				+ count("select count(*) from grocery.item where user_id = ?", userId)
				+ count("select count(*) from grocery.store where user_id = ?", userId)
				+ count("select count(*) from grocery.ok_pair where user_id = ?", userId)
				+ count("select count(*) from grocery.correction_pair where user_id = ?", userId)
				+ count("select count(*) from grocery.migration_run where user_id = ?", userId)
				+ count("select count(*) from vickyshub.grocery_state where user_id = ?", userId) > 0;
	}

	private boolean leave(Long userId) {
		return count("select count(*) from `leave`.setting where user_id = ?", userId)
				+ count("select count(*) from `leave`.holiday where user_id = ?", userId)
				+ count("select count(*) from `leave`.planned_leave where user_id = ?", userId)
				+ count("select count(*) from `leave`.actual_leave where user_id = ?", userId)
				+ count("select count(*) from `leave`.day_note where user_id = ?", userId)
				+ count("select count(*) from vickyshub.leave_state where user_id = ?", userId) > 0;
	}

	private boolean health(Long userId) {
		return count("select count(*) from health.visit where user_id = ?", userId)
				+ count("select count(*) from health.medicine where user_id = ?", userId)
				+ count("select count(*) from health.schedule_log where user_id = ?", userId)
				+ count("select count(*) from health.inventory where user_id = ?", userId)
				+ count("select count(*) from health.vital where user_id = ?", userId)
				+ count("select count(*) from vickyshub.health_state where user_id = ?", userId) > 0;
	}

	private boolean personal(Long userId) {
		return count("select count(*) from persona.setting where user_id = ?", userId)
				+ count("select count(*) from persona.todo where user_id = ?", userId)
				+ count("select count(*) from persona.expense where user_id = ?", userId)
				+ count("select count(*) from persona.due where user_id = ?", userId)
				+ count("select count(*) from vickyshub.personal_state where user_id = ?", userId) > 0;
	}

	private boolean tax(Long userId) {
		return count("select count(*) from tax.setting where user_id = ?", userId)
				+ count("select count(*) from tax.year where user_id = ?", userId)
				+ count("select count(*) from tax.holding where user_id = ?", userId)
				+ count("select count(*) from vickyshub.tax_state where user_id = ?", userId) > 0;
	}

	private long count(String sql, Long userId) {
		Long value = jdbc.queryForObject(sql, Long.class, userId);
		return value == null ? 0L : value;
	}
}
