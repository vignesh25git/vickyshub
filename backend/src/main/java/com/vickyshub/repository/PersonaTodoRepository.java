package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaTodo;

public interface PersonaTodoRepository extends JpaRepository<PersonaTodo, Long> {
	java.util.List<PersonaTodo> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}
