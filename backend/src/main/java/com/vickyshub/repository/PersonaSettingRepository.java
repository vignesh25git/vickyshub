package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaSetting;

public interface PersonaSettingRepository extends JpaRepository<PersonaSetting, Long> {
	java.util.Optional<PersonaSetting> findByUserId(Long userId);
	void deleteByUserId(Long userId);
}
