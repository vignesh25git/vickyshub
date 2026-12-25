package com.vickyshub.tax.setting;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.tax.setting.TaxSetting;

public interface TaxSettingRepository extends JpaRepository<TaxSetting, Long> {
	java.util.Optional<TaxSetting> findByUserId(Long userId);
	void deleteByUserId(Long userId);
}
