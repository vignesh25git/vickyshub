ALTER TABLE `leave`.setting
  ADD CONSTRAINT fk_leave_setting_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE `leave`.holiday
  ADD UNIQUE KEY uk_leave_holiday_id_user (id, user_id),
  ADD CONSTRAINT fk_leave_holiday_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE `leave`.planned_leave
  ADD UNIQUE KEY uk_leave_planned_id_user (id, user_id),
  ADD CONSTRAINT fk_leave_planned_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE `leave`.actual_leave
  DROP FOREIGN KEY fk_leave_actual_plan;

ALTER TABLE `leave`.actual_leave
  ADD UNIQUE KEY uk_leave_actual_id_user (id, user_id),
  ADD CONSTRAINT fk_leave_actual_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_leave_actual_plan_user FOREIGN KEY (from_plan_id, user_id) REFERENCES `leave`.planned_leave (id, user_id);

ALTER TABLE `leave`.day_note
  ADD UNIQUE KEY uk_leave_note_id_user (id, user_id),
  ADD CONSTRAINT fk_leave_note_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

CREATE TABLE IF NOT EXISTS `leave`.migration_run (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL,
  started_at DATETIME(6) NOT NULL,
  finished_at DATETIME(6) NULL,
  holiday_count_before INT NOT NULL DEFAULT 0,
  holiday_count_after INT NOT NULL DEFAULT 0,
  planned_count_before INT NOT NULL DEFAULT 0,
  planned_count_after INT NOT NULL DEFAULT 0,
  actual_count_before INT NOT NULL DEFAULT 0,
  actual_count_after INT NOT NULL DEFAULT 0,
  note_count_before INT NOT NULL DEFAULT 0,
  note_count_after INT NOT NULL DEFAULT 0,
  json_import_done TINYINT(1) NOT NULL DEFAULT 0,
  message VARCHAR(500) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_leave_migration_run_user (user_id),
  CONSTRAINT fk_leave_migration_run_user FOREIGN KEY (user_id) REFERENCES hub.users (id)
);

CREATE TABLE IF NOT EXISTS `leave`.migration_skip (
  id BIGINT NOT NULL AUTO_INCREMENT,
  run_id BIGINT NOT NULL,
  source_table VARCHAR(64) NOT NULL,
  source_id VARCHAR(64) NOT NULL,
  reason VARCHAR(255) NOT NULL,
  raw_data TEXT NOT NULL,
  PRIMARY KEY (id),
  KEY idx_leave_migration_skip_run (run_id),
  CONSTRAINT fk_leave_migration_skip_run FOREIGN KEY (run_id) REFERENCES `leave`.migration_run (id)
);
