package com.vickyshub.grocery.common;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class GroceryUserData {

	private final JdbcTemplate jdbc;

	public GroceryUserData(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public boolean existsFor(Long userId) {
		return count("select count(*) from grocery.purchase where user_id = ?", userId)
				+ count("select count(*) from grocery.item where user_id = ?", userId)
				+ count("select count(*) from grocery.store where user_id = ?", userId)
				+ count("select count(*) from grocery.ok_pair where user_id = ?", userId)
				+ count("select count(*) from grocery.correction_pair where user_id = ?", userId)
				+ count("select count(*) from grocery.migration_run where user_id = ?", userId)
				+ count("select count(*) from vickyshub.grocery_state where user_id = ?", userId) > 0;
	}

	private long count(String sql, Long userId) {
		Long value = jdbc.queryForObject(sql, Long.class, userId);
		return value == null ? 0L : value;
	}
}
