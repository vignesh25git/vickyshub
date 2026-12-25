CREATE TABLE IF NOT EXISTS grocery_state (
  user_id BIGINT NOT NULL,
  payload LONGTEXT NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (user_id)
);

CREATE TABLE IF NOT EXISTS leave_state (
  user_id BIGINT NOT NULL,
  payload LONGTEXT NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (user_id)
);

CREATE TABLE IF NOT EXISTS health_state (
  user_id BIGINT NOT NULL,
  payload LONGTEXT NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (user_id)
);

CREATE TABLE IF NOT EXISTS personal_state (
  user_id BIGINT NOT NULL,
  payload LONGTEXT NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (user_id)
);

CREATE TABLE IF NOT EXISTS tax_state (
  user_id BIGINT NOT NULL,
  payload LONGTEXT NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (user_id)
);
