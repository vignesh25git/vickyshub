package com.vickyshub.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.LeavePlanned;

public interface LeavePlannedRepository extends JpaRepository<LeavePlanned, Long> {

	List<LeavePlanned> findByUserIdOrderByStartDateAscIdAsc(Long userId);

	Optional<LeavePlanned> findByIdAndUserId(Long id, Long userId);

	void deleteByUserId(Long userId);

	long countByUserId(Long userId);
}
