package com.vickyshub.tax;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.math.BigDecimal;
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
import com.vickyshub.repository.UserAccountRepository;
import com.vickyshub.tax.board.TaxBoardDto;
import com.vickyshub.tax.board.TaxBoardService;
import com.vickyshub.tax.calc.TaxCalc;
import com.vickyshub.tax.common.TaxComputeDto;
import com.vickyshub.tax.common.TaxService;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.earning.TaxMonthDto;
import com.vickyshub.tax.income.TaxOtherIncomeDto;
import com.vickyshub.tax.property.TaxPropertyDto;
import com.vickyshub.tax.setting.TaxSettingsDto;
import com.vickyshub.tax.year.TaxExtraDto;
import com.vickyshub.tax.year.TaxYearDto;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
		"vickyshub.admin.username=admin",
		"vickyshub.admin.password=Admin-Test-1"
})
class TaxBoardMatchTest {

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
	private TaxBoardService board;

	@Test
	void boardResultsMatchServerCalculations() {
		saveUser("taxmatch");
		tax.saveSettings("taxmatch", new TaxSettingsDto("2026-27"));
		tax.saveYear("taxmatch", "2026-27", new TaxYearDto("new", "Employer", false, false, true, null, 0, true,
				new TaxExtraDto(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
				Map.of(), List.of(), Map.of(), Map.of(), Map.of(), Map.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
				null, null, null, null, null, null));
		TaxMonthDto month = new TaxMonthDto(new BigDecimal("100000"), new BigDecimal("40000"), BigDecimal.ZERO, BigDecimal.ZERO,
				BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("12000"), BigDecimal.ZERO,
				new BigDecimal("200"), new BigDecimal("5000"), BigDecimal.ZERO, BigDecimal.ZERO);
		for (int i = 0; i < 12; i++) {
			tax.saveMonth("taxmatch", "2026-27", i, month);
		}
		tax.createProperty("taxmatch", "2026-27", new TaxPropertyDto(null, "Flat", "let", new BigDecimal("120000"),
				BigDecimal.ZERO, true, new BigDecimal("10000"), new BigDecimal("20000"), true));
		tax.createOther("taxmatch", "2026-27", new TaxOtherIncomeDto(null, "Savings bank interest", new BigDecimal("8000"), true));

		TaxDocumentDto doc = tax.document("taxmatch");
		TaxComputeDto computed = TaxCalc.compute(doc, "2026-27");
		TaxBoardDto view = board.board("taxmatch", "2026-27", 0);

		assertEquals(computed.fy(), view.compute().fy());
		assertEquals(computed.office().total(), view.compute().office().total());
		assertEquals(computed.used().total(), view.compute().used().total());
		assertEquals(computed.officeNew().total(), view.compute().officeNew().total());
		assertEquals(computed.officeOld().total(), view.compute().officeOld().total());
		assertEquals(computed.t().gross(), view.compute().t().gross());
		assertEquals(computed.used().hp(), view.compute().used().hp());
		assertEquals(computed.tds().recoveredTds(), view.officeTds().recoveredTds());
		assertEquals(computed.officeNew().total() <= computed.officeOld().total() ? "new" : "old", view.cheaper());
		assertEquals(computed.office().total() - computed.tds().recoveredTds(), view.filing().remainOffice());
		assertEquals(computed.used().total() - computed.tds().recoveredTds() - view.advanceTotal(), view.filing().remainItr());
		assertEquals(1, view.properties().size());
		assertEquals(1, view.propsInCalc());
		assertEquals(20000.0, view.propsPrincipal());
		assertEquals(view.takeHome().earnTotal() - view.takeHome().dedTotal(), view.takeHome().net());
		assertEquals(0.0, view.definition().ctc());
		assertFalse(view.empty());
		assertEquals(8000.0, view.otherTotal());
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
