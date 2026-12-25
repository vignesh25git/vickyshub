package com.vickyshub.leave;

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
import com.vickyshub.leave.common.LeaveService;
import com.vickyshub.leave.dashboard.LeaveDashboardDto;
import com.vickyshub.leave.migration.LeaveMigrationService;
import com.vickyshub.leave.migration.LeaveState;
import com.vickyshub.leave.migration.LeaveStateRepository;
import com.vickyshub.leave.migration.LeaveMigrationRun;
import com.vickyshub.leave.migration.LeaveMigrationRunRepository;
import com.vickyshub.repository.UserAccountRepository;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
		"vickyshub.admin.username=admin",
		"vickyshub.admin.password=Admin-Test-1"
})
class LeaveIntegrationTest {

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
	private LeaveService leave;
	@Autowired
	private LeaveMigrationService migration;
	@Autowired
	private LeaveStateRepository states;
	@Autowired
	private LeaveMigrationRunRepository runs;
	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void jsonImportComparesAgainstJsonCountsAndDoesNotReturnAfterDelete() {
		UserAccount user = saveUser("leavejson");
		LeaveState state = new LeaveState();
		state.setUserId(user.getId());
		state.setUpdatedAt(Instant.now());
		state.setPayload("""
				{"settings":{"year":2026,"clAllocation":5,"elAccrual":1.5,"slAccrual":0.5,"slMax":18,
				"carryForward":true,"elBroughtForward":0,"weekends":[0,6],"theme":"light",
				"colors":{"holiday":"#15803d","planned":"#2563eb","actual":"#7c3aed"},
				"openingBalances":{"asOf":"2026-01-01","clAvailable":5,"elCarry":0,"elYear":0,"slAvailable":0,"slAsOf":"2026-01-01"}},
				"holidays":[{"id":"h1","name":"Republic Day","date":"2026-01-26","type":"National"}],
				"plannedLeaves":[],
				"actualLeaves":[{"id":"a1","date":"2026-02-02","type":"CL","halfDay":false,"reason":"Personal"}],
				"dayNotes":{"2026-02-02":"Clinic"}}
				""");
		states.save(state);

		migration.migrateUser(user.getId());
		LeaveMigrationRun run = runs.findByUserId(user.getId()).orElseThrow();
		assertEquals("SUCCESS", run.getStatus());
		assertTrue(run.isJsonImportDone());
		assertEquals(1, run.getHolidayCountAfter());
		assertEquals(1, run.getActualCountAfter());
		assertEquals(1, run.getNoteCountAfter());

		jdbc.update("delete from `leave`.actual_leave where user_id = ?", user.getId());
		jdbc.update("delete from `leave`.holiday where user_id = ?", user.getId());
		jdbc.update("delete from `leave`.day_note where user_id = ?", user.getId());
		migration.migrateUser(user.getId());
		LeaveDashboardDto dash = leave.dashboard("leavejson");
		assertEquals(0, dash.document().actualLeaves().size());
		assertEquals(0, dash.document().holidays().size());
	}

	@Test
	void dashboardUsesServerBalancesForSignedInUser() {
		UserAccount user = saveUser("leaveowner");
		leave.dashboard("leaveowner");
		assertEquals(user.getId(), users.findByUsername("leaveowner").orElseThrow().getId());
		assertTrue(leave.dashboard("leaveowner").balances().CL().available() >= 0);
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
