CREATE TABLE IF NOT EXISTS health.visit (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  visit_date DATE NOT NULL,
  visit_time VARCHAR(16) NULL,
  hospital VARCHAR(160) NULL,
  doctor VARCHAR(120) NULL,
  spec VARCHAR(120) NULL,
  reason VARCHAR(240) NULL,
  symptoms TEXT NULL,
  diagnosis TEXT NULL,
  bp VARCHAR(32) NULL,
  sugar VARCHAR(32) NULL,
  weight VARCHAR(32) NULL,
  temp VARCHAR(32) NULL,
  o2 VARCHAR(32) NULL,
  notes TEXT NULL,
  next_review DATE NULL,
  created_at DATETIME(6) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_health_visit_user_code (user_id, code),
  KEY idx_health_visit_user_date (user_id, visit_date)
);

CREATE TABLE IF NOT EXISTS health.medicine (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  name VARCHAR(160) NOT NULL,
  strength VARCHAR(80) NULL,
  type VARCHAR(40) NULL,
  purpose VARCHAR(160) NULL,
  morning VARCHAR(32) NULL,
  afternoon VARCHAR(32) NULL,
  night VARCHAR(32) NULL,
  timing VARCHAR(80) NULL,
  frequency VARCHAR(32) NULL,
  start_date DATE NULL,
  end_date DATE NULL,
  prescribed_by VARCHAR(120) NULL,
  remarks TEXT NULL,
  status VARCHAR(20) NOT NULL,
  updated_at DATETIME(6) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_health_medicine_user_code (user_id, code),
  KEY idx_health_medicine_user_name (user_id, name)
);

CREATE TABLE IF NOT EXISTS health.schedule_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  medicine_id BIGINT NOT NULL,
  log_date DATE NOT NULL,
  slot VARCHAR(20) NOT NULL,
  dose VARCHAR(32) NULL,
  taken_at DATETIME(6) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_health_schedule (user_id, medicine_id, log_date, slot),
  CONSTRAINT fk_health_schedule_medicine FOREIGN KEY (medicine_id) REFERENCES health.medicine (id)
);

CREATE TABLE IF NOT EXISTS health.inventory (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  medicine_name VARCHAR(160) NOT NULL,
  qty DECIMAL(12, 2) NOT NULL,
  min_qty DECIMAL(12, 2) NOT NULL,
  unit VARCHAR(20) NULL,
  purchase_date DATE NULL,
  expiry_date DATE NULL,
  last_updated DATETIME(6) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_health_inventory_user_code (user_id, code),
  KEY idx_health_inventory_user_med (user_id, medicine_name)
);

CREATE TABLE IF NOT EXISTS health.vital (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  reading_date DATE NOT NULL,
  reading_time VARCHAR(16) NULL,
  bp VARCHAR(32) NULL,
  sugar VARCHAR(32) NULL,
  spo2 VARCHAR(32) NULL,
  temp VARCHAR(32) NULL,
  pulse VARCHAR(32) NULL,
  comment TEXT NULL,
  created_at DATETIME(6) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_health_vital_user_code (user_id, code),
  KEY idx_health_vital_user_date (user_id, reading_date)
);
