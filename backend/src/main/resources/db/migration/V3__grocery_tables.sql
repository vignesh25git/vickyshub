CREATE TABLE IF NOT EXISTS grocery.store (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(120) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_grocery_store_user_name (user_id, name)
);

CREATE TABLE IF NOT EXISTS grocery.item (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(160) NOT NULL,
  default_unit VARCHAR(16) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_grocery_item_user_name (user_id, name)
);

CREATE TABLE IF NOT EXISTS grocery.purchase (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  item_id BIGINT NOT NULL,
  store_id BIGINT NULL,
  qty DECIMAL(12, 3) NOT NULL,
  unit VARCHAR(16) NOT NULL,
  price DECIMAL(12, 2) NOT NULL,
  purchase_date DATE NOT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_grocery_purchase_user_date (user_id, purchase_date),
  KEY idx_grocery_purchase_item (item_id),
  CONSTRAINT fk_grocery_purchase_item FOREIGN KEY (item_id) REFERENCES grocery.item (id),
  CONSTRAINT fk_grocery_purchase_store FOREIGN KEY (store_id) REFERENCES grocery.store (id)
);

CREATE TABLE IF NOT EXISTS grocery.ok_pair (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  left_name VARCHAR(160) NOT NULL,
  right_name VARCHAR(160) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_grocery_ok_pair (user_id, left_name, right_name)
);
