SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS lab_borrow DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE lab_borrow;

CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_user_role CHECK (role IN ('ADMIN', 'STUDENT'))
) ENGINE=InnoDB;

CREATE TABLE lab_room (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_no VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    location VARCHAR(200) NOT NULL,
    capacity INT NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT ck_room_capacity CHECK (capacity > 0)
) ENGINE=InnoDB;

CREATE TABLE equipment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    asset_no VARCHAR(50) NOT NULL UNIQUE,
    equipment_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    room_id BIGINT NOT NULL,
    total_quantity INT NOT NULL,
    available_quantity INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    description VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_equipment_room FOREIGN KEY (room_id) REFERENCES lab_room(id),
    CONSTRAINT ck_equipment_quantity CHECK (total_quantity > 0 AND available_quantity >= 0 AND available_quantity <= total_quantity),
    CONSTRAINT ck_equipment_status CHECK (status IN ('AVAILABLE', 'MAINTENANCE', 'SCRAPPED'))
) ENGINE=InnoDB;

CREATE TABLE borrow_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    equipment_id BIGINT NOT NULL,
    borrower_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    due_date DATE NOT NULL,
    returned_at DATETIME,
    status VARCHAR(20) NOT NULL DEFAULT 'BORROWED',
    purpose VARCHAR(300),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_borrow_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(id),
    CONSTRAINT fk_borrow_user FOREIGN KEY (borrower_id) REFERENCES sys_user(id),
    CONSTRAINT ck_borrow_quantity CHECK (quantity > 0),
    CONSTRAINT ck_borrow_status CHECK (status IN ('BORROWED', 'RETURNED'))
) ENGINE=InnoDB;
