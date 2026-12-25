package com.vickyshub.personal.setting;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.setting.Setting;

public interface PersonalSettingRepository extends JpaRepository<Setting, Long> {
	java.util.Optional<Setting> findByUserId(Long userId);
	void deleteByUserId(Long userId);
}
