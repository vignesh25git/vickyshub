package com.vickyshub.service;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.dto.UserResponse;
import com.vickyshub.dto.UserWriteRequest;
import com.vickyshub.entity.AccountStatus;
import com.vickyshub.entity.Role;
import com.vickyshub.entity.UserAccount;
import com.vickyshub.exception.ApiException;
import com.vickyshub.repository.UserAccountRepository;
import com.vickyshub.security.SessionEndService;

@Service
public class UserService {

	private final UserAccountRepository users;
	private final PasswordEncoder passwords;
	private final UserTrackerData trackerData;
	private final SessionEndService sessions;

	public UserService(
			UserAccountRepository users,
			PasswordEncoder passwords,
			UserTrackerData trackerData,
			SessionEndService sessions) {
		this.users = users;
		this.passwords = passwords;
		this.trackerData = trackerData;
		this.sessions = sessions;
	}

	public List<UserResponse> list() {
		return users.findAll().stream().map(UserResponse::from).toList();
	}

	public UserAccount requireByUsername(String username) {
		return users.findByUsername(username)
				.orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Please sign in"));
	}

	@Transactional
	public UserResponse create(UserWriteRequest request) {
		String username = request.username().trim();
		if (users.existsByUsername(username)) {
			throw new ApiException(HttpStatus.CONFLICT, "That username is already used");
		}
		if (request.password() == null || request.password().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Password is required");
		}
		UserAccount user = new UserAccount();
		user.setUsername(username);
		user.setFullName(request.fullName().trim());
		user.setEmail(blankToNull(request.email()));
		user.setPasswordHash(passwords.encode(request.password()));
		user.setRole(request.role() == null ? Role.USER : request.role());
		user.setStatus(request.status() == null ? AccountStatus.ACTIVE : request.status());
		user.setCreatedAt(Instant.now());
		return UserResponse.from(users.save(user));
	}

	@Transactional
	public UserResponse update(Long id, UserWriteRequest request, String actorUsername) {
		UserAccount user = users.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
		String username = request.username().trim();
		users.findByUsername(username).ifPresent(existing -> {
			if (!existing.getId().equals(id)) {
				throw new ApiException(HttpStatus.CONFLICT, "That username is already used");
			}
		});

		Role nextRole = request.role() == null ? user.getRole() : request.role();
		AccountStatus nextStatus = request.status() == null ? user.getStatus() : request.status();
		boolean losingAdmin = user.getRole() == Role.ADMIN
				&& user.getStatus() == AccountStatus.ACTIVE
				&& (nextRole != Role.ADMIN || nextStatus != AccountStatus.ACTIVE);
		if (losingAdmin && users.countByRoleAndStatus(Role.ADMIN, AccountStatus.ACTIVE) <= 1) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Keep at least one active admin");
		}
		if (user.getUsername().equals(actorUsername) && nextStatus == AccountStatus.INACTIVE) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot deactivate your own login");
		}

		user.setUsername(username);
		user.setFullName(request.fullName().trim());
		user.setEmail(blankToNull(request.email()));
		user.setRole(nextRole);
		user.setStatus(nextStatus);
		if (request.password() != null && !request.password().isBlank()) {
			user.setPasswordHash(passwords.encode(request.password()));
		}
		UserAccount saved = users.save(user);
		if (saved.getStatus() != AccountStatus.ACTIVE) {
			sessions.endSessions(saved.getUsername());
		}
		return UserResponse.from(saved);
	}

	@Transactional
	public void delete(Long id, String actorUsername) {
		UserAccount user = users.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
		if (user.getUsername().equals(actorUsername)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot delete your own login");
		}
		if (user.getRole() == Role.ADMIN && user.getStatus() == AccountStatus.ACTIVE
				&& users.countByRoleAndStatus(Role.ADMIN, AccountStatus.ACTIVE) <= 1) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Keep at least one active admin");
		}
		if (trackerData.existsFor(user.getId())) {
			throw new ApiException(HttpStatus.CONFLICT,
					"This user still has tracker data. Delete is blocked. Deactivate the user instead.");
		}
		users.delete(user);
	}

	private static String blankToNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}
}
