package com.vickyshub.leave;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.List;
import java.util.Map;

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
import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.actual.LeaveActualBoardService;
import com.vickyshub.leave.backup.LeaveBackupRequest;
import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.common.LeaveService;
import com.vickyshub.leave.dashboard.LeaveBalancesDto;
import com.vickyshub.leave.dashboard.LeaveOverviewService;
import com.vickyshub.leave.dashboard.LeaveRangeAnalysisDto;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.planned.LeavePlanningBoardService;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import com.vickyshub.leave.report.LeaveReportBoardService;
import com.vickyshub.leave.setting.LeaveOpeningBalancesDto;
import com.vickyshub.leave.setting.SettingsDto;
import com.vickyshub.repository.UserAccountRepository;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
		"vickyshub.admin.username=admin",
		"vickyshub.admin.password=Admin-Test-1"
})
class LeaveBoardMatchTest {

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
	private LeaveCalc calc;
	@Autowired
	private LeaveOverviewService overview;
	@Autowired
	private LeavePlanningBoardService planning;
	@Autowired
	private LeaveActualBoardService actuals;
	@Autowired
	private LeaveReportBoardService reports;

	@Test
	void boardResultsMatchServerCalculations() {
		UserAccount user = saveUser("leavematch");
		SettingsDto settings = new SettingsDto(
				2026, 5, 1.5, 0.5, 18, true, 2, List.of(0, 6), "light",
				Map.of("holiday", "#15803d", "planned", "#2563eb", "actual", "#7c3aed"),
				new LeaveOpeningBalancesDto("2026-01-01", 5, 2, 0, 1, "2026-01-01"));
		leave.replaceFromBackup("leavematch", new LeaveBackupRequest(
				settings,
				List.of(new HolidayDto(null, "Republic Day", "2026-01-26", "National Holiday")),
				List.of(new PlannedLeaveDto(null, "2026-03-02", "2026-03-03", "EL", "Planned", false, "Trip", null)),
				List.of(
						new ActualLeaveDto(null, "2026-02-02", "CL", false, "Personal", null),
						new ActualLeaveDto(null, "2026-02-03", "SL", true, "Clinic", null)),
				Map.of("2026-02-02", "Clinic")));

		var document = leave.document("leavematch");
		LeaveBalancesDto balances = leave.balances("leavematch");
		var dash = overview.overview("leavematch");
		assertEquals(balances.CL().available(), dash.balances().CL().available());
		assertEquals(balances.EL().available(), dash.balances().EL().available());
		assertEquals(balances.SL().available(), dash.balances().SL().available());
		assertEquals(calc.takenByType(document, 2026).total(), dash.taken().total());

		var plan = document.plannedLeaves().get(0);
		LeaveRangeAnalysisDto analysis = calc.analyzeDateRange(plan.startDate(), plan.endDate(), document, plan.halfDay());
		var board = planning.board("leavematch", "all", "all", "");
		assertEquals(analysis.working(), board.rows().get(0).working());
		assertEquals(analysis.total(), board.rows().get(0).total());
		assertEquals(analysis.chargeable(), board.working());

		var actualBoard = actuals.board("leavematch", "all", "");
		assertEquals(1.5, actualBoard.days());
		assertEquals(1.0, actualBoard.CL());
		assertEquals(0.5, actualBoard.SL());

		var report = reports.board("leavematch", 2026);
		assertEquals(1.0, report.monthly().get(1).CL());
		assertEquals(0.5, report.monthly().get(1).SL());
		assertEquals(balances.total().available(), report.balances().total().available());
		assertEquals(user.getId(), users.findByUsername("leavematch").orElseThrow().getId());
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
