package com.vickyshub.config;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.vickyshub.user.AccountStatus;
import com.vickyshub.user.Role;
import com.vickyshub.user.UserAccount;
import com.vickyshub.user.UserAccountRepository;

@Component
public class AdminBootstrap implements ApplicationRunner {

	private final UserAccountRepository users;
	private final PasswordEncoder passwords;
	private final String username;
	private final String password;

	public AdminBootstrap(
			UserAccountRepository users,
			PasswordEncoder passwords,
			@Value("${vickyshub.admin.username}") String username,
			@Value("${vickyshub.admin.password}") String password) {
		this.users = users;
		this.passwords = passwords;
		this.username = username;
		this.password = password;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (users.count() > 0) {
			return;
		}
		if (password == null || password.isBlank()) {
			throw new IllegalStateException("Set VICKYSHUB_ADMIN_PASSWORD before the first start");
		}
		UserAccount admin = new UserAccount();
		admin.setUsername(username);
		admin.setFullName("Vicky");
		admin.setRole(Role.ADMIN);
		admin.setStatus(AccountStatus.ACTIVE);
		admin.setPasswordHash(passwords.encode(password));
		admin.setCreatedAt(Instant.now());
		users.save(admin);
	}
}
