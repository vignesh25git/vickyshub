package com.vickyshub.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import com.vickyshub.entity.AccountStatus;
import com.vickyshub.entity.Role;
import com.vickyshub.entity.UserAccount;
import com.vickyshub.repository.UserAccountRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@TestPropertySource(properties = {
		"vickyshub.admin.username=admin",
		"vickyshub.admin.password=Admin-Test-1"
})
class SecurityIntegrationTest {

	@Container
	@ServiceConnection
	static MySQLContainer mysql = new MySQLContainer("mysql:8.0")
			.withDatabaseName("vickyshub")
			.withUsername("root")
			.withPassword("test");

	@Autowired
	private MockMvc mvc;
	@Autowired
	private UserAccountRepository users;
	@Autowired
	private PasswordEncoder passwords;

	@Test
	void loginRequiresCsrfAndLocksAfterFailedAttempts() throws Exception {
		saveUser("lockme", "Password-1", Role.USER, AccountStatus.ACTIVE);

		mvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"username\":\"lockme\",\"password\":\"Password-1\"}"))
				.andExpect(status().isForbidden());

		for (int i = 0; i < 5; i++) {
			mvc.perform(post("/api/auth/login")
							.with(csrf())
							.contentType(MediaType.APPLICATION_JSON)
							.content("{\"username\":\"lockme\",\"password\":\"wrong-password\"}"))
					.andExpect(status().isUnauthorized());
		}

		mvc.perform(post("/api/auth/login")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"username\":\"lockme\",\"password\":\"Password-1\"}"))
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.message").value("Too many failed sign-in attempts. Try again later."));
	}

	@Test
	void inactiveUserSessionIsEnded() throws Exception {
		UserAccount user = saveUser("goner", "Password-1", Role.USER, AccountStatus.ACTIVE);
		MvcResult login = mvc.perform(post("/api/auth/login")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"username\":\"goner\",\"password\":\"Password-1\"}"))
				.andExpect(status().isOk())
				.andReturn();
		MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

		mvc.perform(get("/api/auth/me").session(session))
				.andExpect(status().isOk());

		user.setStatus(AccountStatus.INACTIVE);
		users.save(user);

		mvc.perform(get("/api/auth/me").session(session))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("This login is inactive"));
	}

	@Test
	void trackerExportRequiresSignIn() throws Exception {
		mvc.perform(get("/api/tax/export")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/grocery/export")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/leave/export")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/mothers-health/export")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/personal/export")).andExpect(status().isUnauthorized());
	}

	@Test
	void adminCanDeactivateUser() throws Exception {
		saveUser("admin2", "Password-1", Role.ADMIN, AccountStatus.ACTIVE);
		UserAccount target = saveUser("worker", "Password-1", Role.USER, AccountStatus.ACTIVE);
		MvcResult login = mvc.perform(post("/api/auth/login")
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"username\":\"admin2\",\"password\":\"Password-1\"}"))
				.andExpect(status().isOk())
				.andReturn();
		MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

		mvc.perform(put("/api/users/" + target.getId())
						.session(session)
						.with(csrf())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"username\":\"worker\",\"fullName\":\"worker\",\"role\":\"USER\",\"status\":\"INACTIVE\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("INACTIVE"));
	}

	private UserAccount saveUser(String username, String password, Role role, AccountStatus status) {
		UserAccount user = new UserAccount();
		user.setUsername(username);
		user.setFullName(username);
		user.setPasswordHash(passwords.encode(password));
		user.setRole(role);
		user.setStatus(status);
		user.setCreatedAt(Instant.now());
		return users.save(user);
	}
}
