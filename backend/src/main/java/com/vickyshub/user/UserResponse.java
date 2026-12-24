package com.vickyshub.user;

import java.time.Instant;

public record UserResponse(
		Long id,
		String username,
		String fullName,
		String email,
		Role role,
		AccountStatus status,
		Instant createdAt) {

	public static UserResponse from(UserAccount user) {
		return new UserResponse(
				user.getId(),
				user.getUsername(),
				user.getFullName(),
				user.getEmail(),
				user.getRole(),
				user.getStatus(),
				user.getCreatedAt());
	}
}
