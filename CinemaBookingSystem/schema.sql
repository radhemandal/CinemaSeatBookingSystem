-- Cinema Seat Booking System - Database Schema
-- University of Bedfordshire | Student: Radhe Kumar Mandal | ID: 2541151
-- Run this file in MySQL before starting the application

CREATE DATABASE IF NOT EXISTS cinema_db;
USE cinema_db;

-- USER Table
CREATE TABLE IF NOT EXISTS users (
    user_id    INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    email      VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       ENUM('customer','admin') DEFAULT 'customer'
);

-- MOVIE Table
CREATE TABLE IF NOT EXISTS movies (
    movie_id   INT AUTO_INCREMENT PRIMARY KEY,
    movie_name VARCHAR(100) NOT NULL,
    duration   INT          NOT NULL,
    language   VARCHAR(30)  NOT NULL,
    genre      VARCHAR(50)  NOT NULL,
    show_time  DATETIME     NOT NULL
);

-- SEAT Table
CREATE TABLE IF NOT EXISTS seats (
    seat_id     INT AUTO_INCREMENT PRIMARY KEY,
    movie_id    INT NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    status      ENUM('available','reserved','booked') DEFAULT 'available',
    FOREIGN KEY (movie_id) REFERENCES movies(movie_id) ON DELETE CASCADE
);

-- BOOKING Table
CREATE TABLE IF NOT EXISTS bookings (
    booking_id     INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT NOT NULL,
    seat_id        INT NOT NULL,
    booking_date   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    payment_status ENUM('pending','completed','failed') DEFAULT 'pending',
    ticket_id      VARCHAR(20) NOT NULL UNIQUE,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (seat_id) REFERENCES seats(seat_id)
);

-- ─── Seed Data ───────────────────────────────────────────────────────────────

-- Default admin  (password: admin123)
INSERT IGNORE INTO users (username, email, password, role) VALUES
    ('admin', 'admin@cinema.com', 'admin123', 'admin');

-- Sample customer  (password: pass123)
INSERT IGNORE INTO users (username, email, password, role) VALUES
    ('john', 'john@example.com', 'pass123', 'customer');

-- Sample movies
INSERT IGNORE INTO movies (movie_id, movie_name, duration, language, genre, show_time) VALUES
    (1, 'Avengers: Endgame',   181, 'English', 'Action',   '2026-04-10 18:00:00'),
    (2, 'Inception',            148, 'English', 'Sci-Fi',   '2026-04-10 20:30:00'),
    (3, 'The Dark Knight',      152, 'English', 'Drama',    '2026-04-11 17:00:00'),
    (4, 'Interstellar',         169, 'English', 'Sci-Fi',   '2026-04-11 20:00:00'),
    (5, 'Spider-Man: No Way Home', 148, 'English', 'Action', '2026-04-12 19:00:00');

-- Seats for each movie (rows A–E, cols 1–6)
INSERT IGNORE INTO seats (movie_id, seat_number, status)
SELECT m.movie_id,
       CONCAT(r.row_label, c.col_num),
       'available'
FROM   movies m
       JOIN (SELECT 'A' row_label UNION SELECT 'B' UNION SELECT 'C'
             UNION SELECT 'D' UNION SELECT 'E') r
       JOIN (SELECT 1 col_num UNION SELECT 2 UNION SELECT 3
             UNION SELECT 4 UNION SELECT 5 UNION SELECT 6) c;
