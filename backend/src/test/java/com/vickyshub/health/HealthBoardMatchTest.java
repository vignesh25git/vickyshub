package com.vickyshub.health;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import com.vickyshub.entity.AccountStatus;
import com.vickyshub.entity.Role;
import com.vickyshub.entity.UserAccount;
import com.vickyshub.health.calc.HealthCalc;
import com.vickyshub.health.common.HealthService;
import com.vickyshub.health.dashboard.HealthDashboardService;
import com.vickyshub.health.dashboard.HealthOverviewDto;
import com.vickyshub.health.inventory.HealthPlannerService;
import com.vickyshub.health.inventory.InventoryDto;
import com.vickyshub.health.medicine.MedicineDto;
import com.vickyshub.health.report.HealthReportBoardService;
import com.vickyshub.health.schedule.HealthScheduleBoardDto;
import com.vickyshub.health.schedule.ScheduleService;
import com.vickyshub.health.vital.HealthVitalsBoardService;
import com.vickyshub.health.vital.VitalDto;
import com.vickyshub.repository.UserAccountRepository;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
		"vickyshub.admin.username=admin",
		"vickyshub.admin.password=Admin-Test-1"
})
class HealthBoardMatchTest {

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
	private HealthCalc calc;
	@Autowired
	private HealthDashboardService dashboard;
	@Autowired
	private ScheduleService schedule;
	@Autowired
	private HealthPlannerService planner;
	@Autowired
	private HealthVitalsBoardService vitals;
	@Autowired
	private HealthReportBoardService reports;

	@Test
	void boardResultsMatchServerCalculations() {
		saveUser("healthmatch");
		health.createMedicine("healthmatch", new MedicineDto(
				"m1", "Metformin", "500mg", "Tablet", "Sugar", "1", "1", "", "After Food",
				"daily", "2026-01-01", "", "Dr Rao", "", "active", ""));
		health.createInventory("healthmatch", new InventoryDto(
				"i1", "Metformin", new BigDecimal("10"), new BigDecimal("4"), "tab",
				"2026-01-01", "2027-01-01", "", null, null, null));
		health.createVital("healthmatch", new VitalDto(
				"r1", "2026-12-01", "08:00", "150/95", "110", "97", "98.6", "72", "", ""));

		String today = calc.today().toString();
		HealthScheduleBoardDto board = schedule.board("healthmatch", today);
		assertEquals(2, board.totalCount());
		assertEquals(0, board.doneCount());
		assertEquals(0, board.completionPct());

		health.toggleSchedule("healthmatch", today, "m1", "morning");
		board = schedule.board("healthmatch", today);
		assertEquals(1, board.doneCount());
		assertEquals(calc.completionPct(1, 2), board.completionPct());

		HealthOverviewDto overview = dashboard.overview("healthmatch");
		assertEquals(board.totalCount(), overview.todayDueCount());
		assertEquals(board.doneCount(), overview.todayDoneCount());
		assertEquals(board.completionPct(), overview.todayCompletionPct());
		assertEquals(1, overview.activeMedicineCount());

		InventoryDto stock = health.inventory("healthmatch").get(0);
		assertEquals("9.00", stock.qty().toPlainString());
		assertEquals(calc.stockStatus(item(stock)), stock.status());

		var plan = planner.board("healthmatch", LocalDate.parse(today).plusDays(1).toString(), 7);
		assertEquals(1, plan.rows().stream().filter(row -> !row.occasional()).count());
		assertTrue(plan.rows().get(0).needed().compareTo(BigDecimal.ZERO) > 0);

		var vitalBoard = vitals.board("healthmatch");
		assertEquals("high", vitalBoard.readings().get(0).bpStatus());
		assertEquals(calc.bpStatus("150/95"), vitalBoard.readings().get(0).bpStatus());
		assertEquals(overview.todayCompletionPct(), reports.board("healthmatch").todayCompletionPct());
	}

	private com.vickyshub.health.inventory.InventoryItem item(InventoryDto dto) {
		com.vickyshub.health.inventory.InventoryItem row = new com.vickyshub.health.inventory.InventoryItem();
		row.setQty(dto.qty());
		row.setMinQty(dto.minQty());
		return row;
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
