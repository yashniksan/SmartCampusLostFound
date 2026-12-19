-- Smart Campus Lost & Found System - MySQL Database Schema
-- Run this script in phpMyAdmin (XAMPP) or MySQL CLI before launching the Java app.

CREATE DATABASE IF NOT EXISTS smart_campus_lost_found
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_campus_lost_found;

-- 1. Users Table (Stores Student and Admin details)
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
    department VARCHAR(80) DEFAULT 'General',
    phone VARCHAR(20) DEFAULT '',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Items Table (Stores Lost and Found item details)
CREATE TABLE IF NOT EXISTS items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    item_type ENUM('LOST', 'FOUND') NOT NULL,
    item_name VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    location VARCHAR(120) NOT NULL,
    item_date DATE NOT NULL,
    description TEXT,
    status ENUM('OPEN', 'MATCHED', 'CLAIMED', 'CLOSED') NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_items_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 3. Claims Table (Stores item ownership claim requests)
CREATE TABLE IF NOT EXISTS claims (
    claim_id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    claimant_id INT NOT NULL,
    proof_description TEXT NOT NULL,
    claim_status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    admin_remarks VARCHAR(255) DEFAULT '',
    claimed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_claims_item FOREIGN KEY (item_id) REFERENCES items(item_id) ON DELETE CASCADE,
    CONSTRAINT fk_claims_user FOREIGN KEY (claimant_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ============================================================
-- Sample Seed Data (For quick testing & demonstration)
-- ============================================================

INSERT IGNORE INTO users (user_id, full_name, username, email, password, role, department, phone) VALUES
(1, 'Campus Administrator', 'admin', 'admin@campus.edu', 'admin123', 'ADMIN', 'Administration', '9876543210'),
(2, 'Arun Kumar', 'arun', 'arun@campus.edu', 'student123', 'STUDENT', 'Computer Science', '9876500001'),
(3, 'Priya Sharma', 'priya', 'priya@campus.edu', 'student123', 'STUDENT', 'Electronics', '9876500002');

INSERT IGNORE INTO items (item_id, user_id, item_type, item_name, category, location, item_date, description, status) VALUES
(1, 2, 'LOST', 'Black Dell Laptop Charger', 'Electronics', 'Main Library 2nd Floor', '2026-12-10', '65W USB-C black Dell charger with a small blue tape mark.', 'OPEN'),
(2, 3, 'FOUND', 'Dell USB-C Laptop Charger', 'Electronics', 'Main Library Reading Hall', '2026-12-11', 'Found near window seat #14 in the library.', 'OPEN'),
(3, 2, 'LOST', 'Blue Wildcraft Backpack', 'Bags', 'Canteen Block', '2026-12-12', 'Navy blue backpack containing a Java textbook and water bottle.', 'OPEN'),
(4, 3, 'FOUND', 'Silver Casio Wristwatch', 'Accessories', 'Auditorium', '2026-12-13', 'Metallic silver Casio digital watch found near front row.', 'OPEN'),
(5, 3, 'FOUND', 'Student ID Card - CS Dept', 'ID Cards', 'Parking Area', '2026-12-14', 'Laminated campus ID card with blue lanyard.', 'MATCHED');

INSERT IGNORE INTO claims (claim_id, item_id, claimant_id, proof_description, claim_status, admin_remarks) VALUES
(1, 2, 2, 'It has a small blue tape wrapped near the Type-C connector and is 65W.', 'PENDING', 'Awaiting admin verification');
