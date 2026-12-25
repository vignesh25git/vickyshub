package com.vickyshub.grocery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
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
import com.vickyshub.exception.ApiException;
import com.vickyshub.grocery.backup.BackupRequest;
import com.vickyshub.grocery.backup.BackupService;
import com.vickyshub.grocery.correction.CorrectionService;
import com.vickyshub.grocery.dashboard.DashboardService;
import com.vickyshub.grocery.item.ItemHistoryResponse;
import com.vickyshub.grocery.item.ItemService;
import com.vickyshub.grocery.migration.GroceryMigrationJob;
import com.vickyshub.grocery.migration.GroceryMigrationService;
import com.vickyshub.grocery.migration.GroceryState;
import com.vickyshub.grocery.migration.GroceryStateRepository;
import com.vickyshub.grocery.migration.MigrationRun;
import com.vickyshub.grocery.migration.MigrationRunRepository;
import com.vickyshub.grocery.purchase.PurchaseRequest;
import com.vickyshub.grocery.purchase.PurchaseResponse;
import com.vickyshub.grocery.purchase.PurchaseService;
import com.vickyshub.repository.UserAccountRepository;
import com.vickyshub.service.UserService;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
		"vickyshub.admin.username=admin",
		"vickyshub.admin.password=Admin-Test-1"
})
class GroceryIntegrationTest {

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
	private PurchaseService purchases;
	@Autowired
	private BackupService backups;
	@Autowired
	private DashboardService dashboard;
	@Autowired
	private ItemService items;
	@Autowired
	private GroceryMigrationService migration;
	@Autowired
	private MigrationRunRepository runs;
	@Autowired
	private GroceryStateRepository states;
	@Autowired
	private CorrectionService corrections;
	@Autowired
	private UserService userAccounts;
	@Autowired
	private GroceryMigrationJob migrationJob;
	@Autowired
	private JdbcTemplate jdbc;

	private UserAccount owner;
	private UserAccount other;

	@BeforeEach
	void setUp() {
		owner = users.findByUsername("owner").orElseGet(() -> saveUser("owner"));
		other = users.findByUsername("other").orElseGet(() -> saveUser("other"));
		clearGrocery(owner.getId());
		clearGrocery(other.getId());
	}

	private void clearGrocery(Long userId) {
		jdbc.update("delete from grocery.correction_pair where user_id = ?", userId);
		jdbc.update("delete from grocery.purchase where user_id = ?", userId);
		jdbc.update("delete from grocery.item where user_id = ?", userId);
		jdbc.update("delete from grocery.store where user_id = ?", userId);
		jdbc.update("delete from grocery.ok_pair where user_id = ?", userId);
	}

	@Test
	void rejectsUnknownUnitAndKeepsPriceAsTotalPaid() {
		purchases.create("owner", request("Sugar", "110.00", "2", "kg"));
		ApiException error = assertThrows(ApiException.class,
				() -> purchases.create("owner", request("Sugar", "10.00", "1", "bag")));
		assertTrue(error.getMessage().contains("Unit must be one of"));
		assertEquals(1, dashboard.dashboard("owner").purchaseCount());
		assertEquals(new BigDecimal("110.00"), dashboard.dashboard("owner").totalSpent());
	}

	@Test
	void historyKeepsTotalLowestHighestAndAddsComparablePerUnit() {
		purchases.create("owner", request("Atta", "80.00", "1", "kg"));
		purchases.create("owner", request("Atta", "45.00", "500", "g"));
		ItemHistoryResponse history = items.history("owner", "Atta");
		assertEquals(new BigDecimal("45.00"), history.lowest());
		assertEquals(new BigDecimal("80.00"), history.highest());
		assertTrue(history.perUnitComparable());
		assertEquals(new BigDecimal("80.00"), history.lowestPerUnit());
		assertEquals(new BigDecimal("90.00"), history.highestPerUnit());
	}

	@Test
	void backupRejectsInvalidFileBeforeDeletingExistingData() {
		purchases.create("owner", request("Milk", "30.00", "1", "L"));
		BackupRequest bad = new BackupRequest(
				List.of(request("Milk", "30.00", "1", "L"), request("Rice", "50.00", "1", "bag")),
				List.of());
		ApiException error = assertThrows(ApiException.class, () -> backups.load("owner", bad));
		assertTrue(error.getMessage().contains("Existing grocery data was kept"));
		assertEquals(1, dashboard.dashboard("owner").purchaseCount());
		assertEquals("Milk", purchases.list("owner", null).purchases().get(0).item());
	}

	@Test
	void queriesStayLimitedToTheLoggedInUser() {
		purchases.create("owner", request("Tea", "40.00", "1", "pack"));
		purchases.create("other", request("Tea", "90.00", "1", "pack"));
		assertEquals(1, dashboard.dashboard("owner").purchaseCount());
		assertEquals(new BigDecimal("40.00"), dashboard.dashboard("owner").totalSpent());
		assertEquals(new BigDecimal("90.00"), dashboard.dashboard("other").totalSpent());
	}

	@Test
	void jsonImportComparesAgainstJsonTotalsAndDoesNotReturnAfterDelete() {
		UserAccount jsonUser = users.findByUsername("jsonuser").orElseGet(() -> saveUser("jsonuser"));
		GroceryState state = new GroceryState();
		state.setUserId(jsonUser.getId());
		state.setUpdatedAt(Instant.now());
		state.setPayload("""
				{"purchases":[
				  {"item":"Rice","price":100,"qty":5,"unit":"kg","date":"2026-01-01","store":"DMart"},
				  {"item":"Oil","price":150,"qty":1,"unit":"L","date":"2026-01-02"}
				],"okPairs":[]}
				""");
		states.save(state);

		migration.migrateUser(jsonUser.getId());
		MigrationRun run = runs.findByUserId(jsonUser.getId()).orElseThrow();
		assertEquals("SUCCESS", run.getStatus());
		assertTrue(run.isJsonImportDone());
		assertEquals(2, run.getPurchaseCountAfter());
		assertEquals(new BigDecimal("250.00"), run.getTotalAfter());

		jdbc.update("delete from grocery.purchase where user_id = ?", jsonUser.getId());
		jdbc.update("delete from grocery.item where user_id = ?", jsonUser.getId());
		migration.migrateUser(jsonUser.getId());
		assertEquals(0, dashboard.dashboard("jsonuser").purchaseCount());
	}

	@Test
	void unknownUnitPausesMigrationAndKeepsWaitingStatusAfterRollback() {
		UserAccount waitUser = users.findByUsername("waituser").orElseGet(() -> saveUser("waituser"));
		jdbc.update("""
				insert into grocery.item (user_id, name, default_unit) values (?, 'Mystery', 'bag')
				""", waitUser.getId());
		jdbc.update("""
				insert into grocery.purchase (user_id, item_id, qty, unit, price, purchase_date, created_at, updated_at)
				select ?, id, 1, 'bag', 20.00, '2026-01-01', now(6), now(6) from grocery.item where user_id = ? and name = 'Mystery'
				""", waitUser.getId(), waitUser.getId());

		migration.migrateUser(waitUser.getId());
		MigrationRun run = runs.findByUserId(waitUser.getId()).orElseThrow();
		assertEquals("WAITING_FOR_INPUT", run.getStatus());
		assertTrue(run.getMessage().contains("Unknown units"));

		jdbc.update("update grocery.item set default_unit = 'kg' where user_id = ?", waitUser.getId());
		jdbc.update("update grocery.purchase set unit = 'kg' where user_id = ?", waitUser.getId());
		migration.migrateUser(waitUser.getId());
		MigrationRun retried = runs.findByUserId(waitUser.getId()).orElseThrow();
		assertEquals("SUCCESS", retried.getStatus());
		assertEquals(1, retried.getPurchaseCountAfter());
	}

	@Test
	void deletingLastPurchaseRemovesCorrectionPairsFirst() {
		PurchaseResponse first = purchases.create("owner", request("Parachute 50", "90.00", "1", "pack"));
		purchases.create("owner", request("Parachute 100", "140.00", "1", "pack"));
		corrections.markOk("owner", List.of("Parachute 50", "Parachute 100"));
		assertEquals(1, jdbc.queryForObject(
				"select count(*) from grocery.correction_pair where user_id = ?", Integer.class, owner.getId()));

		purchases.delete("owner", first.id());

		assertEquals(0, jdbc.queryForObject(
				"select count(*) from grocery.correction_pair where user_id = ?", Integer.class, owner.getId()));
		assertEquals(1, dashboard.dashboard("owner").purchaseCount());
		assertEquals("Parachute 100", purchases.list("owner", null).purchases().get(0).item());
	}

	@Test
	void backupLoadRemovesCorrectionPairsBeforeDeletingItems() {
		purchases.create("owner", request("Parachute 50", "90.00", "1", "pack"));
		purchases.create("owner", request("Parachute 100", "140.00", "1", "pack"));
		corrections.markOk("owner", List.of("Parachute 50", "Parachute 100"));

		backups.load("owner", new BackupRequest(List.of(request("Milk", "30.00", "1", "L")), List.of()));

		assertEquals(1, dashboard.dashboard("owner").purchaseCount());
		assertEquals("Milk", purchases.list("owner", null).purchases().get(0).item());
		assertEquals(0, jdbc.queryForObject(
				"select count(*) from grocery.correction_pair where user_id = ?", Integer.class, owner.getId()));
	}

	@Test
	void deletingUserWithGroceryDataIsBlockedWithClearMessage() {
		UserAccount doomed = users.findByUsername("groceryuser").orElseGet(() -> saveUser("groceryuser"));
		clearGrocery(doomed.getId());
		purchases.create("groceryuser", request("Rice", "80.00", "1", "kg"));

		ApiException error = assertThrows(ApiException.class, () -> userAccounts.delete(doomed.getId(), "admin"));
		assertTrue(error.getMessage().toLowerCase().contains("deactivate"));
		assertTrue(users.findById(doomed.getId()).isPresent());
		assertEquals(1, dashboard.dashboard("groceryuser").purchaseCount());
	}

	@Test
	void deletingUserWithOnlyMigrationRowsIsBlockedWithClearMessage() {
		UserAccount doomed = users.findByUsername("migrateduser").orElseGet(() -> saveUser("migrateduser"));
		clearGrocery(doomed.getId());
		jdbc.update("delete from grocery.migration_skip where run_id in (select id from grocery.migration_run where user_id = ?)",
				doomed.getId());
		jdbc.update("delete from grocery.migration_run where user_id = ?", doomed.getId());
		migration.migrateUser(doomed.getId());
		assertEquals("SUCCESS", runs.findByUserId(doomed.getId()).orElseThrow().getStatus());
		assertEquals(0, dashboard.dashboard("migrateduser").purchaseCount());

		ApiException error = assertThrows(ApiException.class, () -> userAccounts.delete(doomed.getId(), "admin"));
		assertTrue(error.getMessage().toLowerCase().contains("deactivate"));
		assertTrue(users.findById(doomed.getId()).isPresent());
	}

	@Test
	void deletingUserWithLeaveDataIsBlockedAndAsksToDeactivate() {
		UserAccount doomed = users.findByUsername("leaveuser").orElseGet(() -> saveUser("leaveuser"));
		jdbc.update("""
				insert into `leave`.holiday (user_id, name, holiday_date, type)
				values (?, 'Test holiday', '2026-01-26', 'public')
				""", doomed.getId());

		ApiException error = assertThrows(ApiException.class, () -> userAccounts.delete(doomed.getId(), "admin"));
		assertTrue(error.getMessage().toLowerCase().contains("deactivate"));
		assertTrue(users.findById(doomed.getId()).isPresent());
		jdbc.update("delete from `leave`.holiday where user_id = ?", doomed.getId());
	}

	@Test
	void deletingUserWithoutGroceryDataStillWorks() {
		UserAccount doomed = saveUser("plainuser-" + Instant.now().toEpochMilli());
		userAccounts.delete(doomed.getId(), "admin");
		assertTrue(users.findById(doomed.getId()).isEmpty());
	}

	@Test
	void longMigrationMessageIsTruncatedTo500AndDoesNotThrow() {
		UserAccount longUser = users.findByUsername("longuser").orElseGet(() -> saveUser("longuser"));
		clearGrocery(longUser.getId());
		jdbc.update("delete from grocery.migration_skip where run_id in (select id from grocery.migration_run where user_id = ?)",
				longUser.getId());
		jdbc.update("delete from grocery.migration_run where user_id = ?", longUser.getId());
		for (int i = 0; i < 40; i++) {
			String name = "UnknownItem" + i + "-" + "x".repeat(20);
			jdbc.update("insert into grocery.item (user_id, name, default_unit) values (?, ?, 'bag')",
					longUser.getId(), name);
			jdbc.update("""
					insert into grocery.purchase (user_id, item_id, qty, unit, price, purchase_date, created_at, updated_at)
					select ?, id, 1, 'bag', 20.00, '2026-01-01', now(6), now(6)
					from grocery.item where user_id = ? and name = ?
					""", longUser.getId(), longUser.getId(), name);
		}

		migration.migrateUser(longUser.getId());
		MigrationRun run = runs.findByUserId(longUser.getId()).orElseThrow();
		assertEquals("WAITING_FOR_INPUT", run.getStatus());
		assertTrue(run.getMessage().length() <= 500);
		assertTrue(run.getMessage().startsWith("Unknown units"));
	}

	@Test
	void migrationJobDoesNotStopStartupWhenMigrationFails() {
		migrationJob.run(null);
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

	private PurchaseRequest request(String item, String price, String qty, String unit) {
		return new PurchaseRequest(item, new BigDecimal(price), new BigDecimal(qty), unit, LocalDate.parse("2026-02-01"), "");
	}
}
