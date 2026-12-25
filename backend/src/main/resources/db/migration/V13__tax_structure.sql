ALTER TABLE tax.setting
  ADD CONSTRAINT fk_tax_setting_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE tax.fy_rule
  ADD UNIQUE KEY uk_tax_fy_rule_id_user (id, user_id),
  ADD CONSTRAINT fk_tax_fy_rule_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE tax.year
  ADD UNIQUE KEY uk_tax_year_id_user (id, user_id),
  ADD CONSTRAINT fk_tax_year_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE tax.month_earning
  DROP FOREIGN KEY fk_tax_month_year;

ALTER TABLE tax.month_earning
  ADD UNIQUE KEY uk_tax_month_id_user (id, user_id),
  ADD CONSTRAINT fk_tax_month_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_tax_month_year_user FOREIGN KEY (year_id, user_id) REFERENCES tax.year (id, user_id);

ALTER TABLE tax.definition
  DROP FOREIGN KEY fk_tax_definition_year;

ALTER TABLE tax.definition
  ADD UNIQUE KEY uk_tax_definition_id_user (id, user_id),
  ADD CONSTRAINT fk_tax_definition_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_tax_definition_year_user FOREIGN KEY (year_id, user_id) REFERENCES tax.year (id, user_id);

ALTER TABLE tax.deduction
  DROP FOREIGN KEY fk_tax_deduction_year;

ALTER TABLE tax.deduction
  ADD UNIQUE KEY uk_tax_deduction_id_user (id, user_id),
  ADD CONSTRAINT fk_tax_deduction_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_tax_deduction_year_user FOREIGN KEY (year_id, user_id) REFERENCES tax.year (id, user_id);

ALTER TABLE tax.property
  DROP FOREIGN KEY fk_tax_property_year;

ALTER TABLE tax.property
  ADD UNIQUE KEY uk_tax_property_id_user (id, user_id),
  ADD CONSTRAINT fk_tax_property_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_tax_property_year_user FOREIGN KEY (year_id, user_id) REFERENCES tax.year (id, user_id);

ALTER TABLE tax.holding
  ADD UNIQUE KEY uk_tax_holding_id_user (id, user_id),
  ADD CONSTRAINT fk_tax_holding_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE tax.sale
  DROP FOREIGN KEY fk_tax_sale_year;

ALTER TABLE tax.sale
  ADD UNIQUE KEY uk_tax_sale_id_user (id, user_id),
  ADD CONSTRAINT fk_tax_sale_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_tax_sale_year_user FOREIGN KEY (year_id, user_id) REFERENCES tax.year (id, user_id);

ALTER TABLE tax.dividend
  DROP FOREIGN KEY fk_tax_dividend_year;

ALTER TABLE tax.dividend
  ADD UNIQUE KEY uk_tax_dividend_id_user (id, user_id),
  ADD CONSTRAINT fk_tax_dividend_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_tax_dividend_year_user FOREIGN KEY (year_id, user_id) REFERENCES tax.year (id, user_id);

ALTER TABLE tax.advance_payment
  DROP FOREIGN KEY fk_tax_advance_year;

ALTER TABLE tax.advance_payment
  ADD UNIQUE KEY uk_tax_advance_id_user (id, user_id),
  ADD CONSTRAINT fk_tax_advance_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_tax_advance_year_user FOREIGN KEY (year_id, user_id) REFERENCES tax.year (id, user_id);

ALTER TABLE tax.other_income
  DROP FOREIGN KEY fk_tax_other_income_year;

ALTER TABLE tax.other_income
  ADD UNIQUE KEY uk_tax_other_income_id_user (id, user_id),
  ADD CONSTRAINT fk_tax_other_income_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_tax_other_income_year_user FOREIGN KEY (year_id, user_id) REFERENCES tax.year (id, user_id);

CREATE TABLE IF NOT EXISTS tax.migration_run (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL,
  started_at DATETIME(6) NOT NULL,
  finished_at DATETIME(6) NULL,
  year_count_before INT NOT NULL DEFAULT 0,
  year_count_after INT NOT NULL DEFAULT 0,
  month_count_before INT NOT NULL DEFAULT 0,
  month_count_after INT NOT NULL DEFAULT 0,
  definition_count_before INT NOT NULL DEFAULT 0,
  definition_count_after INT NOT NULL DEFAULT 0,
  deduction_count_before INT NOT NULL DEFAULT 0,
  deduction_count_after INT NOT NULL DEFAULT 0,
  property_count_before INT NOT NULL DEFAULT 0,
  property_count_after INT NOT NULL DEFAULT 0,
  holding_count_before INT NOT NULL DEFAULT 0,
  holding_count_after INT NOT NULL DEFAULT 0,
  sale_count_before INT NOT NULL DEFAULT 0,
  sale_count_after INT NOT NULL DEFAULT 0,
  dividend_count_before INT NOT NULL DEFAULT 0,
  dividend_count_after INT NOT NULL DEFAULT 0,
  advance_count_before INT NOT NULL DEFAULT 0,
  advance_count_after INT NOT NULL DEFAULT 0,
  other_count_before INT NOT NULL DEFAULT 0,
  other_count_after INT NOT NULL DEFAULT 0,
  earn_total_before DECIMAL(14, 2) NOT NULL DEFAULT 0,
  earn_total_after DECIMAL(14, 2) NOT NULL DEFAULT 0,
  rent_total_before DECIMAL(14, 2) NOT NULL DEFAULT 0,
  rent_total_after DECIMAL(14, 2) NOT NULL DEFAULT 0,
  holding_total_before DECIMAL(16, 4) NOT NULL DEFAULT 0,
  holding_total_after DECIMAL(16, 4) NOT NULL DEFAULT 0,
  sale_total_before DECIMAL(16, 4) NOT NULL DEFAULT 0,
  sale_total_after DECIMAL(16, 4) NOT NULL DEFAULT 0,
  other_total_before DECIMAL(14, 2) NOT NULL DEFAULT 0,
  other_total_after DECIMAL(14, 2) NOT NULL DEFAULT 0,
  json_import_done TINYINT(1) NOT NULL DEFAULT 0,
  message VARCHAR(500) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_tax_migration_run_user (user_id),
  CONSTRAINT fk_tax_migration_run_user FOREIGN KEY (user_id) REFERENCES hub.users (id)
);

CREATE TABLE IF NOT EXISTS tax.migration_skip (
  id BIGINT NOT NULL AUTO_INCREMENT,
  run_id BIGINT NOT NULL,
  source_table VARCHAR(64) NOT NULL,
  source_id VARCHAR(64) NOT NULL,
  reason VARCHAR(255) NOT NULL,
  raw_data TEXT NOT NULL,
  PRIMARY KEY (id),
  KEY idx_tax_migration_skip_run (run_id),
  CONSTRAINT fk_tax_migration_skip_run FOREIGN KEY (run_id) REFERENCES tax.migration_run (id)
);
