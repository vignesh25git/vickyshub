ALTER TABLE persona.setting
  ADD CONSTRAINT fk_persona_setting_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.expense_category
  ADD UNIQUE KEY uk_persona_category_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_category_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.expense_subcategory
  DROP FOREIGN KEY fk_persona_subcategory_category;

ALTER TABLE persona.expense_subcategory
  ADD UNIQUE KEY uk_persona_subcategory_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_subcategory_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_persona_subcategory_category_user FOREIGN KEY (category_id, user_id) REFERENCES persona.expense_category (id, user_id);

ALTER TABLE persona.payment_mode
  ADD UNIQUE KEY uk_persona_payment_mode_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_payment_mode_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.due
  ADD UNIQUE KEY uk_persona_due_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_due_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.tax_family
  ADD UNIQUE KEY uk_persona_tax_family_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_tax_family_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.tax_payment
  DROP FOREIGN KEY fk_persona_tax_payment_family;

ALTER TABLE persona.tax_payment
  ADD UNIQUE KEY uk_persona_tax_payment_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_tax_payment_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_persona_tax_payment_family_user FOREIGN KEY (family_id, user_id) REFERENCES persona.tax_family (id, user_id);

ALTER TABLE persona.utility_family
  ADD UNIQUE KEY uk_persona_utility_family_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_utility_family_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.utility_bill
  DROP FOREIGN KEY fk_persona_utility_bill_family;

ALTER TABLE persona.utility_bill
  ADD UNIQUE KEY uk_persona_utility_bill_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_utility_bill_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_persona_utility_bill_family_user FOREIGN KEY (family_id, user_id) REFERENCES persona.utility_family (id, user_id);

ALTER TABLE persona.subscription_family
  ADD UNIQUE KEY uk_persona_subscription_family_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_subscription_family_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.subscription
  DROP FOREIGN KEY fk_persona_subscription_family;

ALTER TABLE persona.subscription
  ADD UNIQUE KEY uk_persona_subscription_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_subscription_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_persona_subscription_parent_user FOREIGN KEY (family_id, user_id) REFERENCES persona.subscription_family (id, user_id);

ALTER TABLE persona.subscription_renewal
  DROP FOREIGN KEY fk_persona_subscription_renewal_family;

ALTER TABLE persona.subscription_renewal
  ADD UNIQUE KEY uk_persona_subscription_renewal_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_subscription_renewal_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_persona_subscription_renewal_family_user FOREIGN KEY (family_id, user_id) REFERENCES persona.subscription_family (id, user_id);

ALTER TABLE persona.expense
  ADD UNIQUE KEY uk_persona_expense_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_expense_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.purchase
  ADD UNIQUE KEY uk_persona_purchase_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_purchase_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.document
  ADD UNIQUE KEY uk_persona_document_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_document_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.rental
  ADD UNIQUE KEY uk_persona_rental_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_rental_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.rent_payment
  DROP FOREIGN KEY fk_persona_rent_payment_rental;

ALTER TABLE persona.rent_payment
  ADD UNIQUE KEY uk_persona_rent_payment_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_rent_payment_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_persona_rent_payment_rental_user FOREIGN KEY (rental_id, user_id) REFERENCES persona.rental (id, user_id);

ALTER TABLE persona.credit_card
  ADD UNIQUE KEY uk_persona_credit_card_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_credit_card_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.cc_payment
  DROP FOREIGN KEY fk_persona_cc_payment_card;

ALTER TABLE persona.cc_payment
  ADD UNIQUE KEY uk_persona_cc_payment_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_cc_payment_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_persona_cc_payment_card_user FOREIGN KEY (card_id, user_id) REFERENCES persona.credit_card (id, user_id);

ALTER TABLE persona.cc_statement_review
  DROP FOREIGN KEY fk_persona_cc_review_card;

ALTER TABLE persona.cc_statement_review
  ADD UNIQUE KEY uk_persona_cc_review_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_cc_review_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_persona_cc_review_card_user FOREIGN KEY (card_id, user_id) REFERENCES persona.credit_card (id, user_id);

ALTER TABLE persona.budget
  ADD UNIQUE KEY uk_persona_budget_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_budget_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.reminder
  ADD UNIQUE KEY uk_persona_reminder_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_reminder_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE persona.todo
  ADD UNIQUE KEY uk_persona_todo_id_user (id, user_id),
  ADD CONSTRAINT fk_persona_todo_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

CREATE TABLE IF NOT EXISTS persona.migration_run (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL,
  started_at DATETIME(6) NOT NULL,
  finished_at DATETIME(6) NULL,
  due_count_before INT NOT NULL DEFAULT 0,
  due_count_after INT NOT NULL DEFAULT 0,
  tax_count_before INT NOT NULL DEFAULT 0,
  tax_count_after INT NOT NULL DEFAULT 0,
  utility_count_before INT NOT NULL DEFAULT 0,
  utility_count_after INT NOT NULL DEFAULT 0,
  subscription_count_before INT NOT NULL DEFAULT 0,
  subscription_count_after INT NOT NULL DEFAULT 0,
  expense_count_before INT NOT NULL DEFAULT 0,
  expense_count_after INT NOT NULL DEFAULT 0,
  purchase_count_before INT NOT NULL DEFAULT 0,
  purchase_count_after INT NOT NULL DEFAULT 0,
  document_count_before INT NOT NULL DEFAULT 0,
  document_count_after INT NOT NULL DEFAULT 0,
  rental_count_before INT NOT NULL DEFAULT 0,
  rental_count_after INT NOT NULL DEFAULT 0,
  card_count_before INT NOT NULL DEFAULT 0,
  card_count_after INT NOT NULL DEFAULT 0,
  budget_count_before INT NOT NULL DEFAULT 0,
  budget_count_after INT NOT NULL DEFAULT 0,
  reminder_count_before INT NOT NULL DEFAULT 0,
  reminder_count_after INT NOT NULL DEFAULT 0,
  todo_count_before INT NOT NULL DEFAULT 0,
  todo_count_after INT NOT NULL DEFAULT 0,
  expense_total_before DECIMAL(14, 2) NOT NULL DEFAULT 0,
  expense_total_after DECIMAL(14, 2) NOT NULL DEFAULT 0,
  purchase_total_before DECIMAL(14, 2) NOT NULL DEFAULT 0,
  purchase_total_after DECIMAL(14, 2) NOT NULL DEFAULT 0,
  due_total_before DECIMAL(14, 2) NOT NULL DEFAULT 0,
  due_total_after DECIMAL(14, 2) NOT NULL DEFAULT 0,
  tax_total_before DECIMAL(14, 2) NOT NULL DEFAULT 0,
  tax_total_after DECIMAL(14, 2) NOT NULL DEFAULT 0,
  utility_total_before DECIMAL(14, 2) NOT NULL DEFAULT 0,
  utility_total_after DECIMAL(14, 2) NOT NULL DEFAULT 0,
  subscription_total_before DECIMAL(14, 2) NOT NULL DEFAULT 0,
  subscription_total_after DECIMAL(14, 2) NOT NULL DEFAULT 0,
  rent_total_before DECIMAL(14, 2) NOT NULL DEFAULT 0,
  rent_total_after DECIMAL(14, 2) NOT NULL DEFAULT 0,
  budget_total_before DECIMAL(14, 2) NOT NULL DEFAULT 0,
  budget_total_after DECIMAL(14, 2) NOT NULL DEFAULT 0,
  json_import_done TINYINT(1) NOT NULL DEFAULT 0,
  message VARCHAR(500) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_persona_migration_run_user (user_id),
  CONSTRAINT fk_persona_migration_run_user FOREIGN KEY (user_id) REFERENCES hub.users (id)
);

CREATE TABLE IF NOT EXISTS persona.migration_skip (
  id BIGINT NOT NULL AUTO_INCREMENT,
  run_id BIGINT NOT NULL,
  source_table VARCHAR(64) NOT NULL,
  source_id VARCHAR(64) NOT NULL,
  reason VARCHAR(255) NOT NULL,
  raw_data TEXT NOT NULL,
  PRIMARY KEY (id),
  KEY idx_persona_migration_skip_run (run_id),
  CONSTRAINT fk_persona_migration_skip_run FOREIGN KEY (run_id) REFERENCES persona.migration_run (id)
);
