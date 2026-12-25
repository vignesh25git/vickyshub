CREATE TABLE IF NOT EXISTS grocery.unit (
  code VARCHAR(16) NOT NULL,
  label VARCHAR(32) NOT NULL,
  PRIMARY KEY (code)
);

INSERT INTO grocery.unit (code, label) VALUES
  ('kg', 'Kilogram'),
  ('g', 'Gram'),
  ('L', 'Litre'),
  ('ml', 'Millilitre'),
  ('pcs', 'Pieces'),
  ('pack', 'Pack'),
  ('bunch', 'Bunch'),
  ('dozen', 'Dozen');

ALTER TABLE grocery.store
  ADD UNIQUE KEY uk_grocery_store_id_user (id, user_id),
  ADD CONSTRAINT fk_grocery_store_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

ALTER TABLE grocery.item
  ADD COLUMN default_unit_code VARCHAR(16) NULL,
  ADD UNIQUE KEY uk_grocery_item_id_user (id, user_id),
  ADD CONSTRAINT fk_grocery_item_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_grocery_item_default_unit FOREIGN KEY (default_unit_code) REFERENCES grocery.unit (code);

ALTER TABLE grocery.purchase
  ADD COLUMN unit_code VARCHAR(16) NULL,
  ADD CONSTRAINT fk_grocery_purchase_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  ADD CONSTRAINT fk_grocery_purchase_unit FOREIGN KEY (unit_code) REFERENCES grocery.unit (code);

ALTER TABLE grocery.purchase
  DROP FOREIGN KEY fk_grocery_purchase_item,
  DROP FOREIGN KEY fk_grocery_purchase_store;

ALTER TABLE grocery.purchase
  ADD CONSTRAINT fk_grocery_purchase_item_user FOREIGN KEY (item_id, user_id) REFERENCES grocery.item (id, user_id),
  ADD CONSTRAINT fk_grocery_purchase_store_user FOREIGN KEY (store_id, user_id) REFERENCES grocery.store (id, user_id);

ALTER TABLE grocery.ok_pair
  ADD CONSTRAINT fk_grocery_ok_pair_user FOREIGN KEY (user_id) REFERENCES hub.users (id);

CREATE TABLE IF NOT EXISTS grocery.correction_pair (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  left_item_id BIGINT NOT NULL,
  right_item_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_grocery_correction_pair (user_id, left_item_id, right_item_id),
  CONSTRAINT chk_grocery_correction_pair_order CHECK (left_item_id < right_item_id),
  CONSTRAINT fk_grocery_correction_pair_user FOREIGN KEY (user_id) REFERENCES hub.users (id),
  CONSTRAINT fk_grocery_correction_pair_left FOREIGN KEY (left_item_id, user_id) REFERENCES grocery.item (id, user_id),
  CONSTRAINT fk_grocery_correction_pair_right FOREIGN KEY (right_item_id, user_id) REFERENCES grocery.item (id, user_id)
);

CREATE TABLE IF NOT EXISTS grocery.migration_run (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL,
  started_at DATETIME(6) NOT NULL,
  finished_at DATETIME(6) NULL,
  purchase_count_before INT NOT NULL DEFAULT 0,
  purchase_count_after INT NOT NULL DEFAULT 0,
  item_count_before INT NOT NULL DEFAULT 0,
  item_count_after INT NOT NULL DEFAULT 0,
  total_before DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
  total_after DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
  json_import_done TINYINT(1) NOT NULL DEFAULT 0,
  message VARCHAR(500) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_grocery_migration_run_user (user_id),
  CONSTRAINT fk_grocery_migration_run_user FOREIGN KEY (user_id) REFERENCES hub.users (id)
);

CREATE TABLE IF NOT EXISTS grocery.migration_skip (
  id BIGINT NOT NULL AUTO_INCREMENT,
  run_id BIGINT NOT NULL,
  source_table VARCHAR(64) NOT NULL,
  source_id VARCHAR(64) NOT NULL,
  reason VARCHAR(255) NOT NULL,
  raw_data TEXT NOT NULL,
  PRIMARY KEY (id),
  KEY idx_grocery_migration_skip_run (run_id),
  CONSTRAINT fk_grocery_migration_skip_run FOREIGN KEY (run_id) REFERENCES grocery.migration_run (id)
);
