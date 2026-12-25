CREATE TABLE IF NOT EXISTS persona.setting (
  user_id BIGINT NOT NULL,
  dark_mode BOOLEAN NOT NULL,
  auto_export BOOLEAN NOT NULL,
  last_auto_export DATETIME(6) NULL,
  currency VARCHAR(8) NOT NULL,
  PRIMARY KEY (user_id)
);

CREATE TABLE IF NOT EXISTS persona.expense_category (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(80) NOT NULL,
  sort_order INT NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_category (user_id, name)
);

CREATE TABLE IF NOT EXISTS persona.expense_subcategory (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  category_id BIGINT NOT NULL,
  name VARCHAR(80) NOT NULL,
  sort_order INT NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_subcategory (user_id, category_id, name),
  CONSTRAINT fk_persona_subcategory_category FOREIGN KEY (category_id) REFERENCES persona.expense_category (id)
);

CREATE TABLE IF NOT EXISTS persona.payment_mode (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(80) NOT NULL,
  sort_order INT NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_payment_mode (user_id, name)
);

CREATE TABLE IF NOT EXISTS persona.due (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  title VARCHAR(160) NOT NULL,
  person VARCHAR(120) NULL,
  amount DECIMAL(12, 2) NOT NULL,
  direction VARCHAR(20) NOT NULL,
  due_date DATE NULL,
  status VARCHAR(20) NOT NULL,
  paid_on DATE NULL,
  notes TEXT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_due (user_id, code)
);

CREATE TABLE IF NOT EXISTS persona.tax_family (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  tax_type VARCHAR(40) NOT NULL,
  account VARCHAR(80) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_tax_family (user_id, code)
);

CREATE TABLE IF NOT EXISTS persona.tax_payment (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  family_id BIGINT NOT NULL,
  title VARCHAR(160) NULL,
  tax_type VARCHAR(40) NOT NULL,
  account VARCHAR(80) NULL,
  fy_start INT NULL,
  half VARCHAR(4) NULL,
  period_label VARCHAR(120) NULL,
  amount DECIMAL(12, 2) NOT NULL,
  paid_on DATE NULL,
  next_due DATE NULL,
  notes TEXT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_tax_payment (user_id, code),
  CONSTRAINT fk_persona_tax_payment_family FOREIGN KEY (family_id) REFERENCES persona.tax_family (id)
);

CREATE TABLE IF NOT EXISTS persona.utility_family (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  name VARCHAR(160) NOT NULL,
  utility_type VARCHAR(40) NULL,
  account VARCHAR(80) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_utility_family (user_id, code)
);

CREATE TABLE IF NOT EXISTS persona.utility_bill (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  family_id BIGINT NOT NULL,
  name VARCHAR(160) NOT NULL,
  utility_type VARCHAR(40) NULL,
  account VARCHAR(80) NULL,
  amount DECIMAL(12, 2) NOT NULL,
  cycle VARCHAR(20) NULL,
  validity_days INT NOT NULL,
  start_date DATE NULL,
  last_paid DATE NULL,
  next_due DATE NULL,
  status VARCHAR(20) NOT NULL,
  notes TEXT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_utility_bill (user_id, code),
  CONSTRAINT fk_persona_utility_bill_family FOREIGN KEY (family_id) REFERENCES persona.utility_family (id)
);

CREATE TABLE IF NOT EXISTS persona.subscription_family (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  name VARCHAR(160) NOT NULL,
  category VARCHAR(40) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_subscription_family (user_id, code)
);

CREATE TABLE IF NOT EXISTS persona.subscription (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  family_id BIGINT NOT NULL,
  name VARCHAR(160) NOT NULL,
  amount DECIMAL(12, 2) NOT NULL,
  cycle VARCHAR(20) NULL,
  start_date DATE NULL,
  last_paid DATE NULL,
  next_due DATE NULL,
  category VARCHAR(40) NULL,
  status VARCHAR(20) NOT NULL,
  notes TEXT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_subscription (user_id, code),
  CONSTRAINT fk_persona_subscription_family FOREIGN KEY (family_id) REFERENCES persona.subscription_family (id)
);

CREATE TABLE IF NOT EXISTS persona.subscription_renewal (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  family_id BIGINT NOT NULL,
  subscription_code VARCHAR(64) NULL,
  amount DECIMAL(12, 2) NOT NULL,
  cycle VARCHAR(20) NULL,
  start_date DATE NULL,
  last_paid DATE NULL,
  next_due DATE NULL,
  logged_on DATE NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_subscription_renewal (user_id, code),
  CONSTRAINT fk_persona_subscription_renewal_family FOREIGN KEY (family_id) REFERENCES persona.subscription_family (id)
);

CREATE TABLE IF NOT EXISTS persona.expense (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  title VARCHAR(160) NOT NULL,
  amount DECIMAL(12, 2) NOT NULL,
  expense_date DATE NOT NULL,
  category VARCHAR(80) NULL,
  subcategory VARCHAR(80) NULL,
  payment_mode VARCHAR(80) NULL,
  notes TEXT NULL,
  source_id VARCHAR(120) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_expense (user_id, code),
  KEY idx_persona_expense_user_date (user_id, expense_date)
);

CREATE TABLE IF NOT EXISTS persona.purchase (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  title VARCHAR(160) NOT NULL,
  amount DECIMAL(12, 2) NOT NULL,
  purchase_date DATE NULL,
  vendor VARCHAR(120) NULL,
  warranty_years DECIMAL(6, 1) NULL,
  warranty_until DATE NULL,
  return_status VARCHAR(20) NOT NULL,
  return_date DATE NULL,
  refund_amount DECIMAL(12, 2) NOT NULL,
  refund_date DATE NULL,
  notes TEXT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_purchase (user_id, code)
);

CREATE TABLE IF NOT EXISTS persona.document (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  doc_type VARCHAR(40) NOT NULL,
  name VARCHAR(160) NOT NULL,
  number VARCHAR(80) NULL,
  provider VARCHAR(120) NULL,
  amount DECIMAL(12, 2) NOT NULL,
  issue_date DATE NULL,
  expiry_date DATE NULL,
  notes TEXT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_document (user_id, code)
);

CREATE TABLE IF NOT EXISTS persona.rental (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  title VARCHAR(160) NOT NULL,
  tenant VARCHAR(120) NULL,
  phone VARCHAR(40) NULL,
  rent_amount DECIMAL(12, 2) NOT NULL,
  amount DECIMAL(12, 2) NOT NULL,
  rent_timing VARCHAR(20) NOT NULL,
  due_day INT NOT NULL,
  agreement_start DATE NULL,
  agreement_months INT NULL,
  agreement_end DATE NULL,
  status VARCHAR(20) NOT NULL,
  notes TEXT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_rental (user_id, code)
);

CREATE TABLE IF NOT EXISTS persona.rent_payment (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  rental_id BIGINT NOT NULL,
  month_key VARCHAR(7) NOT NULL,
  amount DECIMAL(12, 2) NOT NULL,
  paid_on DATE NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_rent_payment (user_id, code),
  CONSTRAINT fk_persona_rent_payment_rental FOREIGN KEY (rental_id) REFERENCES persona.rental (id)
);

CREATE TABLE IF NOT EXISTS persona.credit_card (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  name VARCHAR(160) NOT NULL,
  billing_start_day INT NOT NULL,
  billing_end_day INT NOT NULL,
  statement_day INT NOT NULL,
  grace_period_days INT NOT NULL,
  notes TEXT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_credit_card (user_id, code)
);

CREATE TABLE IF NOT EXISTS persona.cc_payment (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  card_id BIGINT NOT NULL,
  period_key VARCHAR(7) NOT NULL,
  paid_on DATE NULL,
  no_due BOOLEAN NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_cc_payment (user_id, code),
  CONSTRAINT fk_persona_cc_payment_card FOREIGN KEY (card_id) REFERENCES persona.credit_card (id)
);

CREATE TABLE IF NOT EXISTS persona.cc_statement_review (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  card_id BIGINT NOT NULL,
  period_key VARCHAR(7) NOT NULL,
  reviewed_on DATE NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_cc_review (user_id, card_id, period_key),
  CONSTRAINT fk_persona_cc_review_card FOREIGN KEY (card_id) REFERENCES persona.credit_card (id)
);

CREATE TABLE IF NOT EXISTS persona.budget (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  month_key VARCHAR(7) NOT NULL,
  category VARCHAR(80) NOT NULL,
  planned DECIMAL(12, 2) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_budget (user_id, month_key, category)
);

CREATE TABLE IF NOT EXISTS persona.reminder (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  title VARCHAR(160) NOT NULL,
  due_date DATE NULL,
  notes TEXT NULL,
  done BOOLEAN NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_reminder (user_id, code)
);

CREATE TABLE IF NOT EXISTS persona.todo (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(64) NOT NULL,
  title VARCHAR(160) NOT NULL,
  kind VARCHAR(16) NOT NULL,
  due_date DATE NULL,
  amount DECIMAL(12, 2) NOT NULL,
  notes TEXT NULL,
  done BOOLEAN NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_todo (user_id, code)
);
