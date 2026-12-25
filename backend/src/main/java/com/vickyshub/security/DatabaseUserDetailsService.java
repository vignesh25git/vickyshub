package com.vickyshub.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.vickyshub.entity.AccountStatus;
import com.vickyshub.repository.UserAccountRepository;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

	private final UserAccountRepository users;

	public DatabaseUserDetailsService(UserAccountRepository users) {
		this.users = users;
	}

	@Override
	public org.springframework.security.core.userdetails.UserDetails loadUserByUsername(String username) {
		return users.findByUsername(username)
				.map(account -> User.withUsername(account.getUsername())
						.password(account.getPasswordHash())
						.roles(account.getRole().name())
						.disabled(account.getStatus() != AccountStatus.ACTIVE)
						.build())
				.orElseThrow(() -> new UsernameNotFoundException(username));
	}
}
