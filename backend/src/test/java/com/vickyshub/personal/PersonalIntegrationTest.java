package com.vickyshub.personal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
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
import com.vickyshub.personal.common.PersonalService;
import com.vickyshub.personal.due.DueDto;
import com.vickyshub.personal.expense.ExpenseDto;
import com.vickyshub.personal.migration.PersonalMigrationRun;
import com.vickyshub.personal.migration.PersonalMigrationRunRepository;
import com.vickyshub.personal.migration.PersonalMigrationService;
import com.vickyshub.personal.migration.PersonalState;
import com.vickyshub.personal.migration.PersonalStateRepository;
import com.vickyshub.repository.UserAccountRepository;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
		"vickyshub.admin.username=admin",
		"vickyshub.admin.password=Admin-Test-1"
})
class PersonalIntegrationTest {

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
	private PersonalService personal;
	@Autowired
	private PersonalMigrationService migration;
	@Autowired
	private PersonalStateRepository states;
	@Autowired
	private PersonalMigrationRunRepository runs;
	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void jsonImportComparesCountsAndDoesNotReturnAfterDelete() {
		UserAccount user = saveUser("personaljson");
		PersonalState state = new PersonalState();
		state.setUserId(user.getId());
		state.setUpdatedAt(Instant.now());
		state.setPayload("""
				{"dues":[{"id":"d1","title":"Rent share","amount":100,"direction":"i_owe","status":"open"}],
				"expenses":[{"id":"e1","title":"Milk","amount":40,"date":"2026-01-10","category":"Groceries"}],
				"taxes":[],"utilities":[],"subscriptions":[],"purchases":[],"documents":[],
				"rentals":[],"creditCards":[],"budgets":[],"reminders":[],"todos":[]}
				""");
		states.save(state);

		migration.migrateUser(user.getId());
		PersonalMigrationRun run = runs.findByUserId(user.getId()).orElseThrow();
		assertEquals("SUCCESS", run.getStatus());
		assertTrue(run.isJsonImportDone());
		assertEquals(1, run.getDueCountAfter());
		assertEquals(1, run.getExpenseCountAfter());
		assertEquals(0, new BigDecimal("40.00").compareTo(run.getExpenseTotalAfter()));

		jdbc.update("delete from persona.due where user_id = ?", user.getId());
		jdbc.update("delete from persona.expense where user_id = ?", user.getId());
		migration.migrateUser(user.getId());
		assertEquals(0, personal.dues("personaljson").size());
		assertEquals(0, personal.expenses("personaljson").size());
	}

	@Test
	void perRecordDueAndExpenseCreateAndDelete() {
		saveUser("personalowner");
		DueDto due = personal.createDue("personalowner", new DueDto(
				"d-new", "Loan", "Sam", new BigDecimal("25.00"), "owed_to_me", "2026-02-01", "open", "", ""));
		assertEquals("d-new", due.id());
		ExpenseDto expense = personal.createExpense("personalowner", new ExpenseDto(
				"e-new", "Tea", new BigDecimal("12.50"), "2026-02-02", "Food", "", "Cash", "", null));
		assertEquals("e-new", expense.id());
		assertEquals(1, personal.dues("personalowner").size());
		assertEquals(1, personal.expenses("personalowner").size());
		personal.deleteDue("personalowner", "d-new");
		personal.deleteExpense("personalowner", "e-new");
		assertEquals(0, personal.dues("personalowner").size());
		assertEquals(0, personal.expenses("personalowner").size());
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
