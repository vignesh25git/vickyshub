package com.vickyshub.health;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import com.vickyshub.entity.AccountStatus;
import com.vickyshub.entity.Role;
import com.vickyshub.entity.UserAccount;
import com.vickyshub.health.common.HealthService;
import com.vickyshub.health.migration.HealthMigrationRun;
import com.vickyshub.health.migration.HealthMigrationRunRepository;
import com.vickyshub.health.migration.HealthMigrationService;
import com.vickyshub.health.migration.HealthState;
import com.vickyshub.health.migration.HealthStateRepository;
import com.vickyshub.health.visit.VisitDto;
import com.vickyshub.repository.UserAccountRepository;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
		"vickyshub.admin.username=admin",
		"vickyshub.admin.password=Admin-Test-1"
})
class HealthIntegrationTest {

	@Container
	@ServiceConnection
	static MySQLContainer mysql = new MySQLContainer("mysql:8.0")
			.withDatabaseName("vickyshub")
			.withUsername("root")
			.withPassword("test");

	@Autowired
	private UserAccountRepository users;
	@Autowired
	private PasswordEncoder passwords;
	@Autowired
	private HealthService health;
	@Autowired
	private HealthMigrationService migration;
	@Autowired
	private HealthStateRepository states;
	@Autowired
	private HealthMigrationRunRepository runs;
	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void jsonImportComparesCountsAndDoesNotReturnAfterDelete() {
		UserAccount user = saveUser("healthjson");
		HealthState state = new HealthState();
		state.setUserId(user.getId());
		state.setUpdatedAt(Instant.now());
		state.setPayload("""
				{"keys":{"mht-visits":[{"id":"v1","date":"2026-01-10","hospital":"City"}],
				"mht-medicines":[{"id":"m1","name":"Metformin","status":"active"}],
				"mht-schedule":[],
				"mht-inventory":[{"id":"i1","med":"Metformin","qty":10,"minQty":2}],
				"mht-vitals":[{"id":"r1","date":"2026-01-11","bp":"120/80"}]}}
				""");
		states.save(state);

		migration.migrateUser(user.getId());
		HealthMigrationRun run = runs.findByUserId(user.getId()).orElseThrow();
		assertEquals("SUCCESS", run.getStatus());
		assertTrue(run.isJsonImportDone());
		assertEquals(1, run.getVisitCountAfter());
		assertEquals(1, run.getMedicineCountAfter());
		assertEquals(1, run.getInventoryCountAfter());
		assertEquals(1, run.getVitalCountAfter());

		jdbc.update("delete from health.visit where user_id = ?", user.getId());
		jdbc.update("delete from health.vital where user_id = ?", user.getId());
		migration.migrateUser(user.getId());
		assertEquals(0, health.visits("healthjson").size());
		assertEquals(0, health.vitals("healthjson").size());
	}

	@Test
	void perRecordVisitCreateAndDelete() {
		saveUser("healthowner");
		VisitDto created = health.createVisit("healthowner", new VisitDto(
				"v-new", "2026-02-01", "10:00", "Clinic", "Dr Rao", "", "Checkup",
				"", "", "", "", "", "", "", "", "", ""));
		assertEquals("v-new", created.id());
		assertEquals(1, health.visits("healthowner").size());
		health.deleteVisit("healthowner", "v-new");
		assertEquals(0, health.visits("healthowner").size());
	}

	private UserAccount saveUser(String username) {
		UserAccount user = new UserAccount();
		user.setUsername(username);
		user.setFullName(username);
		user.setPasswordHash(passwords.encode("Password-1"));
		user.setRole(Role.USER);
		user.setStatus(AccountStatus.ACTIVE);
		user.setCreatedAt(Instant.now());
		return users.save(user);
	}
}
