USE ppu_supplies_db;
CREATE TABLE IF NOT EXISTS uniform_categories (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(80) NOT NULL UNIQUE) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS uniforms (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(120) NOT NULL UNIQUE, category_id INT NOT NULL, description VARCHAR(255) NULL,
  CONSTRAINT fk_uniform_cat FOREIGN KEY (category_id) REFERENCES uniform_categories(id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS uniform_stock (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, uniform_id BIGINT NOT NULL, size VARCHAR(10) NOT NULL, quantity INT NOT NULL DEFAULT 0,
  CONSTRAINT chk_ustock CHECK (quantity >= 0),
  CONSTRAINT fk_ustock_uniform FOREIGN KEY (uniform_id) REFERENCES uniforms(id) ON DELETE CASCADE,
  UNIQUE KEY uq_uniform_size (uniform_id, size)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS uniform_issuance (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, uniform_id BIGINT NOT NULL, size VARCHAR(10) NOT NULL, student_id BIGINT NOT NULL,
  quantity INT NOT NULL, issued_by BIGINT NOT NULL, issued_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, remarks VARCHAR(255) NULL,
  CONSTRAINT chk_uiss CHECK (quantity > 0),
  CONSTRAINT fk_uiss_uniform FOREIGN KEY (uniform_id) REFERENCES uniforms(id),
  CONSTRAINT fk_uiss_student FOREIGN KEY (student_id) REFERENCES users(id),
  CONSTRAINT fk_uiss_officer FOREIGN KEY (issued_by) REFERENCES users(id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS temporary_passes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, pass_no VARCHAR(20) NULL UNIQUE, student_id BIGINT NOT NULL,
  reason VARCHAR(500) NOT NULL, needed_date DATE NOT NULL,
  status ENUM('Pending','Approved','Rejected','Revoked') NOT NULL DEFAULT 'Pending',
  valid_from DATE NULL, valid_until DATE NULL, review_remarks VARCHAR(500) NULL, revoke_reason VARCHAR(500) NULL,
  reviewed_by BIGINT NULL, reviewed_at TIMESTAMP NULL DEFAULT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_pass_student FOREIGN KEY (student_id) REFERENCES users(id),
  CONSTRAINT fk_pass_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(id),
  INDEX idx_pass_status (status), INDEX idx_pass_student (student_id)
) ENGINE=InnoDB;
INSERT IGNORE INTO uniform_categories(name) VALUES ('Upper Wear'),('Lower Wear'),('PE Uniform');
