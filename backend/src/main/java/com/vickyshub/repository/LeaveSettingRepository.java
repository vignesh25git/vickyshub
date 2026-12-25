package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.LeaveSetting;

public interface LeaveSettingRepository extends JpaRepository<LeaveSetting, Long> {
}
