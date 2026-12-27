-- Equipment loan system: database structure (MySQL 8).
-- Run this file first, and then 2-mock-data.sql.
--
-- WARNING: it deletes the tables of the "college_equipment" database and creates them again.
--
-- The structure is the same as the one the server creates from the classes in
-- server/src/main/java/com/college/loans/entity.

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS college_equipment CHARACTER SET utf8mb4;
USE college_equipment;

-- Tables that point to other tables are dropped first.
DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS returns;
DROP TABLE IF EXISTS loans;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS users;

-- Login accounts: students, warehouse managers and admins.
CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    email         VARCHAR(120) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,                 -- BCrypt, never the password itself
    full_name     VARCHAR(100) NOT NULL,
    role          ENUM ('ADMIN', 'STUDENT', 'WAREHOUSE_MANAGER') NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
);

-- users 1:1 students. Name and email are kept only in users.
CREATE TABLE students (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL,
    national_id VARCHAR(9)  NOT NULL,
    blocked     BIT(1)      NOT NULL,                    -- 1 = blocked by the warehouse manager
    created_at  DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_students_user UNIQUE (user_id),
    CONSTRAINT uk_students_national_id UNIQUE (national_id),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE categories (
    id   BIGINT      NOT NULL AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_categories_name UNIQUE (name)
);

-- categories 1:N items. Every row is one physical item with its own barcode.
CREATE TABLE items (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    barcode     VARCHAR(30)  NOT NULL,
    name        VARCHAR(100) NOT NULL,
    category_id BIGINT       NOT NULL,
    status      ENUM ('IN_INSPECTION', 'OK', 'RETIRED') NOT NULL,
    created_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_items_barcode UNIQUE (barcode),
    INDEX idx_items_category_status (category_id, status),
    CONSTRAINT fk_items_category FOREIGN KEY (category_id) REFERENCES categories (id)
);

-- students 1:N loans, items 1:N loans. A booking becomes a loan when the item is handed over.
CREATE TABLE loans (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    student_id   BIGINT      NOT NULL,
    item_id      BIGINT      NOT NULL,
    pickup_date  DATE        NOT NULL,
    return_date  DATE        NOT NULL,
    status       ENUM ('AWAITING_PICKUP', 'CANCELLED_NOT_COLLECTED', 'ON_LOAN', 'RETURNED') NOT NULL,
    picked_up_at DATETIME(6) NULL,
    picked_up_by BIGINT      NULL,                       -- the manager who handed over the item
    returned_at  DATETIME(6) NULL,
    created_at   DATETIME(6) NOT NULL,
    version      BIGINT      NOT NULL,                   -- optimistic locking (@Version)
    PRIMARY KEY (id),
    INDEX idx_loans_item_dates (item_id, pickup_date, return_date),
    INDEX idx_loans_student_status (student_id, status),
    CONSTRAINT fk_loans_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_loans_item FOREIGN KEY (item_id) REFERENCES items (id),
    CONSTRAINT fk_loans_picked_up_by FOREIGN KEY (picked_up_by) REFERENCES users (id),
    CONSTRAINT chk_loan_dates CHECK (return_date >= pickup_date),
    CONSTRAINT chk_max_7_days CHECK (return_date <= pickup_date + INTERVAL '7' DAY)
);

-- loans 1:1 returns. loan_id is the primary key and also the foreign key, so a loan has one return at most.
CREATE TABLE returns (
    loan_id        BIGINT       NOT NULL,
    item_condition ENUM ('DAMAGED', 'MINOR_DEFECT', 'MISSING_ACCESSORY', 'OK') NOT NULL,
    description    VARCHAR(500) NULL,
    photo_url      VARCHAR(300) NULL,
    recorded_by    BIGINT       NOT NULL,                -- the manager who recorded the return
    recorded_at    DATETIME(6)  NOT NULL,
    PRIMARY KEY (loan_id),
    CONSTRAINT fk_returns_loan FOREIGN KEY (loan_id) REFERENCES loans (id),
    CONSTRAINT fk_returns_recorded_by FOREIGN KEY (recorded_by) REFERENCES users (id),
    CONSTRAINT chk_description_required CHECK (item_condition = 'OK' OR description IS NOT NULL)
);

-- loans 1:N notifications.
CREATE TABLE notifications (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    loan_id     BIGINT       NOT NULL,
    notify_type ENUM ('CANCELLED', 'OVERDUE', 'REMINDER', 'RETURN_RECEIPT') NOT NULL,
    message     VARCHAR(800) NOT NULL,
    created_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_notifications_loan FOREIGN KEY (loan_id) REFERENCES loans (id)
);

-- No foreign key on purpose: the history does not depend on the rows it describes.
CREATE TABLE audit_log (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    table_name   VARCHAR(30)   NOT NULL,
    record_id    BIGINT        NOT NULL,
    action       VARCHAR(30)   NOT NULL,
    details      VARCHAR(1000) NULL,
    performed_by VARCHAR(120)  NOT NULL,
    logged_at    DATETIME(6)   NOT NULL,
    PRIMARY KEY (id)
);

-- Nobody can change or delete rows of the audit log.
CREATE TRIGGER trg_audit_no_update BEFORE UPDATE ON audit_log
    FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'audit_log is append-only';
CREATE TRIGGER trg_audit_no_delete BEFORE DELETE ON audit_log
    FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'audit_log is append-only';
