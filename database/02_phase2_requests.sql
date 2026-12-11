USE ppu_supplies_db;
CREATE TABLE IF NOT EXISTS supply_categories (
  id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(80) NOT NULL UNIQUE, description VARCHAR(200) NULL
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS supplies (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(120) NOT NULL UNIQUE, unit VARCHAR(30) NOT NULL DEFAULT 'pc',
  category_id INT NOT NULL, quantity INT NOT NULL DEFAULT 0, min_stock INT NOT NULL DEFAULT 10, description VARCHAR(255) NULL,
  CONSTRAINT chk_qty CHECK (quantity >= 0), CONSTRAINT chk_min CHECK (min_stock >= 0),
  CONSTRAINT fk_supply_cat FOREIGN KEY (category_id) REFERENCES supply_categories(id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS supply_requests (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, request_no VARCHAR(20) NULL UNIQUE, requester_id BIGINT NOT NULL,
  purpose VARCHAR(500) NOT NULL,
  status ENUM('Pending','Endorsed','Approved','Rejected','Released') NOT NULL DEFAULT 'Pending',
  officer_id BIGINT NULL, officer_remarks VARCHAR(500) NULL, officer_at TIMESTAMP NULL DEFAULT NULL,
  head_id BIGINT NULL, head_remarks VARCHAR(500) NULL, head_at TIMESTAMP NULL DEFAULT NULL,
  rejected_by VARCHAR(30) NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_req_user FOREIGN KEY (requester_id) REFERENCES users(id),
  CONSTRAINT fk_req_officer FOREIGN KEY (officer_id) REFERENCES users(id),
  CONSTRAINT fk_req_head FOREIGN KEY (head_id) REFERENCES users(id),
  INDEX idx_req_status (status), INDEX idx_req_user (requester_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS supply_request_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, request_id BIGINT NOT NULL, supply_id BIGINT NOT NULL,
  qty_requested INT NOT NULL, qty_released INT NOT NULL DEFAULT 0,
  CONSTRAINT chk_item_qty CHECK (qty_requested > 0 AND qty_released >= 0 AND qty_released <= qty_requested),
  CONSTRAINT fk_item_req FOREIGN KEY (request_id) REFERENCES supply_requests(id) ON DELETE CASCADE,
  CONSTRAINT fk_item_supply FOREIGN KEY (supply_id) REFERENCES supplies(id),
  UNIQUE KEY uq_req_supply (request_id, supply_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS supply_releases (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, request_id BIGINT NOT NULL UNIQUE, receipt_no VARCHAR(20) NULL UNIQUE,
  released_by BIGINT NOT NULL, received_by VARCHAR(120) NOT NULL, released_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_rel_req FOREIGN KEY (request_id) REFERENCES supply_requests(id),
  CONSTRAINT fk_rel_user FOREIGN KEY (released_by) REFERENCES users(id)
) ENGINE=InnoDB;
INSERT IGNORE INTO supply_categories(name,description) VALUES ('Paper Products','Bond paper, notebooks'),('Writing Materials','Pens, pencils, markers'),('Office Supplies','Folders, staplers, tape');
