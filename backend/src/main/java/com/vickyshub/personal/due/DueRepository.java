package com.vickyshub.personal.due;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.due.Due;

public interface DueRepository extends JpaRepository<Due, Long> {
	java.util.List<Due> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
	java.util.Optional<Due> findByUserIdAndCode(Long userId, String code);
}

