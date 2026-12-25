package com.vickyshub.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.AccountStatus;
import com.vickyshub.entity.Role;
import com.vickyshub.entity.UserAccount;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

	Optional<UserAccount> findByUsername(String username);

	boolean existsByUsername(String username);

	long countByRoleAndStatus(Role role, AccountStatus status);
}
