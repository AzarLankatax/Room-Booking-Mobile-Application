CREATE DATABASE IF NOT EXISTS ecostay CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecostay;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('guest','admin') NOT NULL DEFAULT 'guest',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE rooms (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type ENUM('Cabin','EcoPod') NOT NULL,
    description TEXT,
    price_per_night DECIMAL(10,2) NOT NULL,
    image_url VARCHAR(255) DEFAULT NULL
);

CREATE TABLE room_bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    room_id INT NOT NULL,
    check_in DATE NOT NULL,
    check_out DATE NOT NULL,
    guests INT NOT NULL,
    status ENUM('Booked','Cancelled') DEFAULT 'Booked',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rb_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_rb_room FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

CREATE TABLE activities (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    available_date DATE NOT NULL,
    max_participants INT NOT NULL
);

CREATE TABLE activity_reservations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    activity_id INT NOT NULL,
    reservation_date DATE NOT NULL,
    participants INT NOT NULL,
    status ENUM('Reserved','Cancelled') DEFAULT 'Reserved',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ar_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_ar_activity FOREIGN KEY (activity_id) REFERENCES activities(id) ON DELETE CASCADE
);

-- Sample admin (password = admin123)
-- If admin login fails, run in browser: http://localhost/ecostay_api/update_admin_password.php
INSERT INTO users (name, email, password, role) VALUES (
  'System Admin',
  'admin@ecostay.com',
  '$2y$10$u8pP1IuN5U0K9xq2An80vOZKpGe7oyH5lZyZSeZ1qK1SOu8C9aG.S',
  'admin'
);

