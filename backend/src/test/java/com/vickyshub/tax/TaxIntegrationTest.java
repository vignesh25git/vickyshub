package com.vickyshub.tax;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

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
import com.vickyshub.repository.UserAccountRepository;
import com.vickyshub.tax.common.TaxCalc;
import com.vickyshub.tax.common.TaxComputeDto;
import com.vickyshub.tax.common.TaxService;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.holding.TaxHoldingDto;
import com.vickyshub.tax.migration.TaxMigrationRun;
import com.vickyshub.tax.migration.TaxMigrationRunRepository;
import com.vickyshub.tax.migration.TaxMigrationService;
import com.vickyshub.tax.migration.TaxState;
import com.vickyshub.tax.migration.TaxStateRepository;
import com.vickyshub.tax.property.TaxPropertyDto;
import com.vickyshub.tax.year.TaxYearDto;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
		"vickyshub.admin.username=admin",
		"vickyshub.admin.password=Admin-Test-1"
})
class TaxIntegrationTest {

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
	private TaxService tax;
	@Autowired
	private TaxMigrationService migration;
	@Autowired
	private TaxStateRepository states;
	@Autowired
	private TaxMigrationRunRepository runs;
	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void jsonImportComparesCountsAndDoesNotReturnAfterDelete() {
		UserAccount user = saveUser("taxjson");
		TaxState state = new TaxState();
		state.setUserId(user.getId());
		state.setUpdatedAt(Instant.now());
		state.setPayload("""
				{"fy":"2026-27","years":{"2026-27":{"regime":"new","employer":"Employer","metro":false,
				"foodAddToGross":false,"ptDeduct":true,"takeHomeMonth":0,"propsSeeded":true,
				"extra":{"rentPaid":0,"eduLoan":0,"donation":0,"houseLoanPrev":0,"profTax":0},
				"months":[{"basic":1000,"hra":0,"special":0,"conveyance":0,"medical":0,"payout":0,"arrears":0,"food":0,"pf":0,"vpf":0,"pt":0,"it":0,"hraEx":0,"foodEx":0}],
				"def":{},"c80":{},"via":{},"ccd":{},
				"props":[{"name":"Flat","type":"let","rent":12000,"muni":0,"interest":500,"principal":0,"inCalc":true}],
				"sales":[],"dividends":[],"advance":[],"otherIncome":[]}},
				"extraYears":{},"holdings":[{"id":"h1","type":"EQ","name":"Fund","date":"2024-01-01","qty":1,"price":10,"charges":0,"fmv":0}]}
				""");
		states.save(state);

		migration.migrateUser(user.getId());
		TaxMigrationRun run = runs.findByUserId(user.getId()).orElseThrow();
		assertEquals("SUCCESS", run.getStatus());
		assertTrue(run.isJsonImportDone());
		assertEquals(1, run.getYearCountAfter());
		assertEquals(1, run.getHoldingCountAfter());
		assertEquals(1, tax.holdings("taxjson").size());

		TaxPropertyDto imported = tax.properties("taxjson", "2026-27").get(0);
		assertEquals(Boolean.FALSE, imported.hasLoan());
		assertTrue(TaxCalc.loanOn(new TaxPropertyDto(null, "Flat", "let", new BigDecimal("12000"), BigDecimal.ZERO,
				null, new BigDecimal("500"), BigDecimal.ZERO, true)));

		jdbc.update("delete from tax.holding where user_id = ?", user.getId());
		migration.migrateUser(user.getId());
		assertEquals(0, tax.holdings("taxjson").size());
	}

	@Test
	void perRecordHoldingAndMissingHasLoanMatchCurrentRules() {
		saveUser("taxowner");
		TaxHoldingDto holding = tax.createHolding("taxowner", new TaxHoldingDto(
				"lot-1", "EQ", "Index", "2025-04-01", new BigDecimal("2"), new BigDecimal("15"), BigDecimal.ZERO, BigDecimal.ZERO));
		assertEquals("lot-1", holding.id());
		assertEquals(1, tax.holdings("taxowner").size());
		tax.deleteHolding("taxowner", "lot-1");
		assertEquals(0, tax.holdings("taxowner").size());

		assertTrue(TaxCalc.loanOn(new TaxPropertyDto(null, "Home", "self", BigDecimal.ZERO, BigDecimal.ZERO,
				null, new BigDecimal("100"), BigDecimal.ZERO, true)));
		assertFalse(TaxCalc.loanOn(new TaxPropertyDto(null, "Home", "self", BigDecimal.ZERO, BigDecimal.ZERO,
				false, new BigDecimal("100"), BigDecimal.ZERO, true)));
	}

	@Test
	void computeKeepsMissingHasLoanInterest() {
		TaxPropertyDto missing = new TaxPropertyDto(null, "Home", "let", new BigDecimal("100000"), BigDecimal.ZERO,
				null, new BigDecimal("10000"), BigDecimal.ZERO, true);
		TaxYearDto year = new TaxYearDto("new", "Employer", false, false, true, null, 0, true,
				null, Map.of(), List.of(), Map.of(), Map.of(), Map.of(), Map.of(),
				List.of(missing), List.of(), List.of(), List.of(), List.of(),
				null, null, null, null, null, null);
		TaxComputeDto computed = TaxCalc.compute(new TaxDocumentDto("2026-27", Map.of("2026-27", year), Map.of(), List.of()), "2026-27");
		assertEquals(60000.0, computed.hp());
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
