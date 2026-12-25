package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaDue;

public interface PersonaDueRepository extends JpaRepository<PersonaDue, Long> {
	java.util.List<PersonaDue> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
