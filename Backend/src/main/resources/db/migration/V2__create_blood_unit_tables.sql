-- Blood Units Table
CREATE TABLE IF NOT EXISTS blood_units (
    blood_unit_id BIGINT NOT NULL AUTO_INCREMENT,
    barcode VARCHAR(50) NOT NULL UNIQUE,
    donor_id BIGINT NOT NULL,
    blood_group VARCHAR(20) NOT NULL,
    rh_factor VARCHAR(10) NOT NULL,
    volume_ml INT NOT NULL,
    collection_date DATE NOT NULL,
    collection_time TIME NOT NULL,
    expiry_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    notes VARCHAR(500),
    is_whole_blood BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    created_by BIGINT NOT NULL,
    PRIMARY KEY (blood_unit_id),
    FOREIGN KEY (donor_id) REFERENCES donors(donor_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    INDEX idx_barcode (barcode),
    INDEX idx_blood_group (blood_group),
    INDEX idx_status (status),
    INDEX idx_expiry_date (expiry_date),
    INDEX idx_collection_date (collection_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Blood Unit History Table
CREATE TABLE IF NOT EXISTS blood_unit_history (
    history_id BIGINT NOT NULL AUTO_INCREMENT,
    blood_unit_id BIGINT NOT NULL,
    status_from VARCHAR(20),
    status_to VARCHAR(20) NOT NULL,
    changed_at DATETIME NOT NULL,
    changed_by BIGINT NOT NULL,
    notes VARCHAR(500),
    PRIMARY KEY (history_id),
    FOREIGN KEY (blood_unit_id) REFERENCES blood_units(blood_unit_id),
    FOREIGN KEY (changed_by) REFERENCES users(user_id),
    INDEX idx_blood_unit_id (blood_unit_id),
    INDEX idx_changed_at (changed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
