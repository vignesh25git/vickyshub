CREATE TABLE IF NOT EXISTS tax.setting (
  user_id BIGINT NOT NULL,
  current_fy VARCHAR(16) NOT NULL,
  PRIMARY KEY (user_id)
);

CREATE TABLE IF NOT EXISTS tax.fy_rule (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  fy_key VARCHAR(16) NOT NULL,
  label VARCHAR(80) NULL,
  start_year INT NULL,
  std_new DECIMAL(12, 2) NULL,
  std_old DECIMAL(12, 2) NULL,
  rebate_new_limit DECIMAL(12, 2) NULL,
  rebate_new_max DECIMAL(12, 2) NULL,
  rebate_old_limit DECIMAL(12, 2) NULL,
  rebate_old_max DECIMAL(12, 2) NULL,
  food_cap DECIMAL(12, 2) NULL,
  food_new BOOLEAN NULL,
  stcg_eq DECIMAL(8, 4) NULL,
  ltcg_eq DECIMAL(8, 4) NULL,
  ltcg_ex DECIMAL(12, 2) NULL,
  ltcg_ot DECIMAL(8, 4) NULL,
  new_slabs TEXT NULL,
  old_slabs TEXT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_tax_fy_rule (user_id, fy_key)
);

CREATE TABLE IF NOT EXISTS tax.year (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  fy_key VARCHAR(16) NOT NULL,
  regime VARCHAR(8) NOT NULL,
  employer VARCHAR(120) NULL,
  metro BOOLEAN NOT NULL,
  food_add_to_gross BOOLEAN NOT NULL,
  pt_deduct BOOLEAN NOT NULL,
  actual_till INT NULL,
  take_home_month INT NOT NULL,
  rent_paid DECIMAL(12, 2) NOT NULL,
  edu_loan DECIMAL(12, 2) NOT NULL,
  donation DECIMAL(12, 2) NOT NULL,
  house_loan_prev DECIMAL(12, 2) NOT NULL,
  prof_tax DECIMAL(12, 2) NOT NULL,
  earn_cols TEXT NULL,
  props_seeded BOOLEAN NOT NULL,
  new_slabs TEXT NULL,
  old_slabs TEXT NULL,
  std_new DECIMAL(12, 2) NULL,
  std_old DECIMAL(12, 2) NULL,
  food_cap DECIMAL(12, 2) NULL,
  food_new BOOLEAN NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_tax_year (user_id, fy_key)
);

CREATE TABLE IF NOT EXISTS tax.month_earning (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  year_id BIGINT NOT NULL,
  month_index INT NOT NULL,
  basic DECIMAL(12, 2) NOT NULL,
  hra DECIMAL(12, 2) NOT NULL,
  special DECIMAL(12, 2) NOT NULL,
  conveyance DECIMAL(12, 2) NOT NULL,
  medical DECIMAL(12, 2) NOT NULL,
  payout DECIMAL(12, 2) NOT NULL,
  arrears DECIMAL(12, 2) NOT NULL,
  food DECIMAL(12, 2) NOT NULL,
  pf DECIMAL(12, 2) NOT NULL,
  vpf DECIMAL(12, 2) NOT NULL,
  pt DECIMAL(12, 2) NOT NULL,
  it DECIMAL(12, 2) NOT NULL,
  hra_ex DECIMAL(12, 2) NOT NULL,
  food_ex DECIMAL(12, 2) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_tax_month (year_id, month_index),
  CONSTRAINT fk_tax_month_year FOREIGN KEY (year_id) REFERENCES tax.year (id)
);

CREATE TABLE IF NOT EXISTS tax.definition (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  year_id BIGINT NOT NULL,
  component VARCHAR(32) NOT NULL,
  monthly DECIMAL(12, 2) NOT NULL,
  annual DECIMAL(12, 2) NOT NULL,
  comment VARCHAR(400) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_tax_definition (year_id, component),
  CONSTRAINT fk_tax_definition_year FOREIGN KEY (year_id) REFERENCES tax.year (id)
);

CREATE TABLE IF NOT EXISTS tax.deduction (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  year_id BIGINT NOT NULL,
  section VARCHAR(8) NOT NULL,
  item_key VARCHAR(32) NOT NULL,
  amount_a DECIMAL(12, 2) NOT NULL,
  amount_d DECIMAL(12, 2) NOT NULL,
  amount_pe DECIMAL(12, 2) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_tax_deduction (year_id, section, item_key),
  CONSTRAINT fk_tax_deduction_year FOREIGN KEY (year_id) REFERENCES tax.year (id)
);

CREATE TABLE IF NOT EXISTS tax.property (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  year_id BIGINT NOT NULL,
  name VARCHAR(160) NOT NULL,
  prop_type VARCHAR(16) NOT NULL,
  rent DECIMAL(12, 2) NOT NULL,
  muni DECIMAL(12, 2) NOT NULL,
  has_loan BOOLEAN NOT NULL,
  interest DECIMAL(12, 2) NOT NULL,
  principal DECIMAL(12, 2) NOT NULL,
  in_calc BOOLEAN NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_tax_property_year FOREIGN KEY (year_id) REFERENCES tax.year (id)
);

CREATE TABLE IF NOT EXISTS tax.holding (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  hold_type VARCHAR(32) NULL,
  name VARCHAR(160) NOT NULL,
  buy_date DATE NULL,
  qty DECIMAL(16, 4) NOT NULL,
  price DECIMAL(16, 4) NOT NULL,
  charges DECIMAL(12, 2) NOT NULL,
  fmv DECIMAL(16, 4) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_tax_holding (user_id, code)
);

CREATE TABLE IF NOT EXISTS tax.sale (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  year_id BIGINT NOT NULL,
  lot_code VARCHAR(64) NULL,
  buy_date DATE NULL,
  sale_date DATE NULL,
  name VARCHAR(160) NULL,
  qty DECIMAL(16, 4) NOT NULL,
  sale_amount DECIMAL(16, 4) NOT NULL,
  cost DECIMAL(16, 4) NOT NULL,
  kind VARCHAR(16) NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_tax_sale_year FOREIGN KEY (year_id) REFERENCES tax.year (id)
);

CREATE TABLE IF NOT EXISTS tax.dividend (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  year_id BIGINT NOT NULL,
  source VARCHAR(160) NULL,
  amount DECIMAL(12, 2) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_tax_dividend_year FOREIGN KEY (year_id) REFERENCES tax.year (id)
);

CREATE TABLE IF NOT EXISTS tax.advance_payment (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  year_id BIGINT NOT NULL,
  due_label VARCHAR(40) NOT NULL,
  amount DECIMAL(12, 2) NOT NULL,
  note VARCHAR(240) NULL,
  sort_order INT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_tax_advance_year FOREIGN KEY (year_id) REFERENCES tax.year (id)
);

CREATE TABLE IF NOT EXISTS tax.other_income (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  year_id BIGINT NOT NULL,
  name VARCHAR(160) NOT NULL,
  amount DECIMAL(12, 2) NOT NULL,
  tta BOOLEAN NOT NULL,
  sort_order INT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_tax_other_income_year FOREIGN KEY (year_id) REFERENCES tax.year (id)
);
