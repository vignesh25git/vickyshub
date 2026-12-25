package com.vickyshub.personal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;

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
import com.vickyshub.personal.board.PersonalBoardDto;
import com.vickyshub.personal.board.PersonalBoardService;
import com.vickyshub.personal.calc.PersonalCalc;
import com.vickyshub.personal.calc.PersonalStatusCalc;
import com.vickyshub.personal.common.PersonalService;
import com.vickyshub.personal.due.DueDto;
import com.vickyshub.personal.expense.ExpenseDto;
import com.vickyshub.personal.purchase.PurchaseDto;
import com.vickyshub.personal.utility.UtilityDto;
import com.vickyshub.repository.UserAccountRepository;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
		"vickyshub.admin.username=admin",
		"vickyshub.admin.password=Admin-Test-1"
})
class PersonalBoardMatchTest {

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
	private PersonalBoardService board;
	@Autowired
	private PersonalCalc calc;
	@Autowired
	private PersonalStatusCalc status;

	@Test
	void boardResultsMatchServerCalculations() {
		saveUser("personalmatch");
		personal.createDue("personalmatch", new DueDto("d1", "Friend", "Ravi", new BigDecimal("500"), "i_owe",
				calc.today().minusDays(2).toString(), "open", "", ""));
		personal.createUtility("personalmatch", new UtilityDto("u1", "Jio", "Mobile", "", new BigDecimal("299"),
				"prepaid", 30, calc.todayKey(), calc.todayKey(), "", "active", "", "u1", ""));
		personal.createExpense("personalmatch", new ExpenseDto("e1", "Lunch", new BigDecimal("200"), calc.todayKey(),
				"Food", "Lunch", "Cash", "", ""));
		personal.createPurchase("personalmatch", new PurchaseDto("p1", "Phone", new BigDecimal("10000"), calc.todayKey(),
				"", new BigDecimal("1"), "", "kept", "", BigDecimal.ZERO, "", ""));

		PersonalBoardDto view = board.board("personalmatch", calc.currentMonth(), "", "", "", calc.currentMonth(),
				calc.currentMonth(), "", 7);
		assertEquals(1, view.dues().size());
		assertEquals("Open", view.dues().get(0).statusLabel());
		assertTrue(view.dues().get(0).days() < 0);
		assertEquals(status.dueLabel(calc.today().minusDays(2).toString()).text(), view.attention().get(0).due().text());
		assertTrue(view.dashboard().overdueCount() > 0);
		assertEquals(1, view.utilityStats().activeCount());
		assertEquals(status.utilPayStatus(view.document().utilities().get(0)).label(), view.utilities().get(0).status().label());
		assertEquals(0, view.expenses().total().compareTo(new BigDecimal("200")));
		assertEquals(1, view.expenses().count());
		assertEquals("In warranty", view.purchases().get(0).warranty().label());
		assertEquals(calc.addYears(calc.today(), new BigDecimal("1")).toString(), view.document().purchases().get(0).warrantyUntil());
		assertFalse(view.document().utilities().get(0).nextDue().isBlank());
		assertEquals(calc.nextFromCycle(calc.today(), "prepaid", 30).toString(), view.document().utilities().get(0).nextDue());
		assertEquals(view.dashboard().monthSpend().compareTo(new BigDecimal("200")), 0);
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
