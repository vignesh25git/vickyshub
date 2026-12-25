ALTER TABLE health.visit
  ADD UNIQUE KEY uk_health_visit_id_user (id, user_id),
  ADD CONSTRAINT fk_health_visit_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE health.medicine
  ADD UNIQUE KEY uk_health_medicine_id_user (id, user_id),
  ADD CONSTRAINT fk_health_medicine_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE health.schedule_log
  DROP FOREIGN KEY fk_health_schedule_medicine;

ALTER TABLE health.schedule_log
  ADD UNIQUE KEY uk_health_schedule_id_user (id, user_id),
  ADD CONSTRAINT fk_health_schedule_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_health_schedule_medicine_user FOREIGN KEY (medicine_id, user_id) REFERENCES health.medicine (id, user_id);

ALTER TABLE health.inventory
  ADD UNIQUE KEY uk_health_inventory_id_user (id, user_id),
  ADD CONSTRAINT fk_health_inventory_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE health.vital
  ADD UNIQUE KEY uk_health_vital_id_user (id, user_id),
  ADD CONSTRAINT fk_health_vital_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

CREATE TABLE IF NOT EXISTS health.migration_run (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL,
  started_at DATETIME(6) NOT NULL,
  finished_at DATETIME(6) NULL,
  visit_count_before INT NOT NULL DEFAULT 0,
  visit_count_after INT NOT NULL DEFAULT 0,
  medicine_count_before INT NOT NULL DEFAULT 0,
  medicine_count_after INT NOT NULL DEFAULT 0,
  schedule_count_before INT NOT NULL DEFAULT 0,
  schedule_count_after INT NOT NULL DEFAULT 0,
  inventory_count_before INT NOT NULL DEFAULT 0,
  inventory_count_after INT NOT NULL DEFAULT 0,
  vital_count_before INT NOT NULL DEFAULT 0,
  vital_count_after INT NOT NULL DEFAULT 0,
  inventory_qty_before DECIMAL(12, 2) NOT NULL DEFAULT 0,
  inventory_qty_after DECIMAL(12, 2) NOT NULL DEFAULT 0,
  json_import_done TINYINT(1) NOT NULL DEFAULT 0,
  message VARCHAR(500) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_health_migration_run_user (user_id),
  CONSTRAINT fk_health_migration_run_user FOREIGN KEY (user_id) REFERENCES hub.users (id)
);

CREATE TABLE IF NOT EXISTS health.migration_skip (
  id BIGINT NOT NULL AUTO_INCREMENT,
  run_id BIGINT NOT NULL,
  source_table VARCHAR(64) NOT NULL,
  source_id VARCHAR(64) NOT NULL,
  reason VARCHAR(255) NOT NULL,
  raw_data TEXT NOT NULL,
  PRIMARY KEY (id),
  KEY idx_health_migration_skip_run (run_id),
  CONSTRAINT fk_health_migration_skip_run FOREIGN KEY (run_id) REFERENCES health.migration_run (id)
);
