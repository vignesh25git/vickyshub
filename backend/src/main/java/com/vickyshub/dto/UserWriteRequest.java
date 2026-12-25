package com.vickyshub.dto;

import com.vickyshub.entity.AccountStatus;
import com.vickyshub.entity.Role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserWriteRequest(
		@NotBlank @Size(min = 3, max = 40) String username,
		@NotBlank @Size(max = 80) String fullName,
		@Size(max = 120) String email,
		@Size(min = 6, max = 72) String password,
		Role role,
		AccountStatus status) {
}
