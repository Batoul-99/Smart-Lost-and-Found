-- Smart Lost and Found — schema for a fresh local development database.
-- Provided by the project author; account records and private sample data omitted.
-- No database or tables are dropped by this script.
CREATE DATABASE IF NOT EXISTS lostfound CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE lostfound;

CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    password_salt VARCHAR(64) NOT NULL,
    role ENUM('USER','ADMIN') NOT NULL DEFAULT 'USER',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE categories (
    category_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(60) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE item_reports (
    report_id INT PRIMARY KEY AUTO_INCREMENT,
    report_type ENUM('LOST','FOUND') NOT NULL,
    owner_id INT NOT NULL,
    category_id INT NOT NULL,
    title VARCHAR(120) NOT NULL,
    description TEXT,
    color VARCHAR(40),
    brand VARCHAR(60),
    distinguishing_features VARCHAR(255),
    item_date DATE NOT NULL,
    location_description VARCHAR(150) NOT NULL,
    held_at VARCHAR(150),
    photo_path VARCHAR(255),
    private_details VARCHAR(255),
    status ENUM('OPEN','RESOLVED','RETURNED','EXPIRED','CLOSED') NOT NULL DEFAULT 'OPEN',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_report_owner FOREIGN KEY (owner_id) REFERENCES users(user_id),
    CONSTRAINT fk_report_category FOREIGN KEY (category_id) REFERENCES categories(category_id),
    INDEX idx_report_type_status (report_type, status),
    INDEX idx_report_date (item_date)
);

CREATE TABLE report_history (
    history_id INT PRIMARY KEY AUTO_INCREMENT,
    report_id INT NOT NULL,
    changed_by INT NOT NULL,
    action VARCHAR(30) NOT NULL,
    field_name VARCHAR(60),
    old_value TEXT,
    new_value TEXT,
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_report FOREIGN KEY (report_id) REFERENCES item_reports(report_id) ON DELETE CASCADE,
    CONSTRAINT fk_history_user FOREIGN KEY (changed_by) REFERENCES users(user_id)
);

CREATE TABLE match_results (
    match_id INT PRIMARY KEY AUTO_INCREMENT,
    lost_report_id INT NOT NULL,
    found_report_id INT NOT NULL,
    score DECIMAL(5,2) NOT NULL,
    score_details VARCHAR(500),
    match_status ENUM('SUGGESTED','NOT_A_MATCH','CLAIMED') NOT NULL DEFAULT 'SUGGESTED',
    calculated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_match_lost FOREIGN KEY (lost_report_id) REFERENCES item_reports(report_id) ON DELETE CASCADE,
    CONSTRAINT fk_match_found FOREIGN KEY (found_report_id) REFERENCES item_reports(report_id) ON DELETE CASCADE,
    UNIQUE KEY uq_match_pair (lost_report_id, found_report_id)
);

CREATE TABLE claims (
    claim_id INT PRIMARY KEY AUTO_INCREMENT,
    found_report_id INT NOT NULL,
    lost_report_id INT,
    claimant_id INT NOT NULL,
    ownership_explanation TEXT NOT NULL,
    identifying_details TEXT,
    status ENUM('PENDING','UNDER_REVIEW','APPROVED','REJECTED','RETURNED') NOT NULL DEFAULT 'PENDING',
    reviewer_id INT,
    decision_date DATETIME,
    decision_reason VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_claim_found FOREIGN KEY (found_report_id) REFERENCES item_reports(report_id) ON DELETE CASCADE,
    CONSTRAINT fk_claim_lost FOREIGN KEY (lost_report_id) REFERENCES item_reports(report_id) ON DELETE SET NULL,
    CONSTRAINT fk_claim_claimant FOREIGN KEY (claimant_id) REFERENCES users(user_id),
    CONSTRAINT fk_claim_reviewer FOREIGN KEY (reviewer_id) REFERENCES users(user_id),
    INDEX idx_claim_status (status)
);

CREATE TABLE claim_history (
    claim_history_id INT PRIMARY KEY AUTO_INCREMENT,
    claim_id INT NOT NULL,
    old_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    changed_by INT NOT NULL,
    reason VARCHAR(255),
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_claimhist_claim FOREIGN KEY (claim_id) REFERENCES claims(claim_id) ON DELETE CASCADE,
    CONSTRAINT fk_claimhist_user FOREIGN KEY (changed_by) REFERENCES users(user_id)
);

CREATE TABLE notifications (
    notification_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    type ENUM('MATCH','CLAIM','REPORT','SYSTEM') NOT NULL,
    message VARCHAR(255) NOT NULL,
    related_report_id INT,
    related_claim_id INT,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_notif_report FOREIGN KEY (related_report_id) REFERENCES item_reports(report_id) ON DELETE SET NULL,
    CONSTRAINT fk_notif_claim FOREIGN KEY (related_claim_id) REFERENCES claims(claim_id) ON DELETE SET NULL,
    INDEX idx_notif_user_read (user_id, is_read)
);

INSERT INTO categories (name, description) VALUES
('Electronic Devices', 'Phones, laptops, tablets, headphones'),
('Personal Belongings', 'Bags, wallets, keys, glasses'),
('Documents and Accessories', 'ID cards, notebooks, watches, jewelry'),
('Clothing', 'Jackets, scarves, caps');
