package com.vickyshub.service;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.repository.UserAccountRepository;

@Component
@Order(10)
public class DataMigrationService implements ApplicationRunner {

	private final JdbcTemplate jdbc;
	private final UserAccountRepository users;

	public DataMigrationService(JdbcTemplate jdbc, UserAccountRepository users) {
		this.jdbc = jdbc;
		this.users = users;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		try {
			copyUsers();
		}
		catch (RuntimeException ex) {
			org.slf4j.LoggerFactory.getLogger(DataMigrationService.class)
					.error("Startup data copy did not finish. The app will still start.", ex);
		}
	}

	private void copyUsers() {
		if (users.count() > 0) {
			return;
		}
		Integer oldCount = jdbc.queryForObject(
				"select count(*) from information_schema.tables where table_schema = 'vickyshub' and table_name = 'users'",
				Integer.class);
		if (oldCount == null || oldCount == 0) {
			return;
		}
		jdbc.update("""
				insert into hub.users (id, username, full_name, email, password_hash, role, status, created_at)
				select id, username, full_name, email, password_hash, role, status, created_at
				from vickyshub.users
				""");
	}
}
