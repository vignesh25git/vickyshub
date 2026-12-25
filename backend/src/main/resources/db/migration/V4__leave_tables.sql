CREATE TABLE IF NOT EXISTS `leave`.setting (
  user_id BIGINT NOT NULL,
  year INT NOT NULL,
  cl_allocation DECIMAL(6, 1) NOT NULL,
  el_accrual DECIMAL(6, 1) NOT NULL,
  sl_accrual DECIMAL(6, 1) NOT NULL,
  sl_max DECIMAL(6, 1) NOT NULL,
  carry_forward BOOLEAN NOT NULL,
  el_brought_forward DECIMAL(6, 1) NOT NULL,
  weekends VARCHAR(20) NOT NULL,
  theme VARCHAR(16) NOT NULL,
  color_holiday VARCHAR(16) NOT NULL,
  color_planned VARCHAR(16) NOT NULL,
  color_actual VARCHAR(16) NOT NULL,
  opening_as_of DATE NOT NULL,
  cl_available DECIMAL(6, 1) NOT NULL,
  el_carry DECIMAL(6, 1) NOT NULL,
  el_year DECIMAL(6, 1) NOT NULL,
  sl_available DECIMAL(6, 1) NOT NULL,
  sl_as_of DATE NOT NULL,
  PRIMARY KEY (user_id)
);

CREATE TABLE IF NOT EXISTS `leave`.holiday (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(120) NOT NULL,
  holiday_date DATE NOT NULL,
  type VARCHAR(40) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_leave_holiday_user_date (user_id, holiday_date)
);

CREATE TABLE IF NOT EXISTS `leave`.planned_leave (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  type VARCHAR(8) NOT NULL,
  status VARCHAR(20) NOT NULL,
  half_day BOOLEAN NOT NULL,
  reason VARCHAR(240) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_leave_planned_user_start (user_id, start_date)
);

CREATE TABLE IF NOT EXISTS `leave`.actual_leave (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  leave_date DATE NOT NULL,
  type VARCHAR(8) NOT NULL,
  half_day BOOLEAN NOT NULL,
  reason VARCHAR(240) NOT NULL,
  from_plan_id BIGINT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_leave_actual_user_date (user_id, leave_date),
  KEY idx_leave_actual_plan (from_plan_id),
  CONSTRAINT fk_leave_actual_plan FOREIGN KEY (from_plan_id) REFERENCES `leave`.planned_leave (id)
);

CREATE TABLE IF NOT EXISTS `leave`.day_note (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  note_date DATE NOT NULL,
  note VARCHAR(500) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_leave_note_user_date (user_id, note_date)
);
