-- ========================================
-- Script SQL untuk membuat database Eisenhower Matrix
-- Jalankan script ini di phpMyAdmin XAMPP
-- ========================================

-- Buat database
CREATE DATABASE IF NOT EXISTS eisenhower_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- Gunakan database
USE eisenhower_db;

-- Tabel tasks akan dibuat otomatis oleh Hibernate
-- Tapi jika ingin membuat manual, gunakan query berikut:

-- CREATE TABLE IF NOT EXISTS tasks (
--     id BIGINT NOT NULL AUTO_INCREMENT,
--     title VARCHAR(100) NOT NULL,
--     description VARCHAR(500),
--     is_urgent TINYINT(1) NOT NULL DEFAULT 0,
--     is_important TINYINT(1) NOT NULL DEFAULT 0,
--     due_date DATE,
--     status VARCHAR(20) NOT NULL DEFAULT 'TODO',
--     PRIMARY KEY (id)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Contoh data sample (opsional)
-- INSERT INTO tasks (title, description, is_urgent, is_important, status) VALUES
-- ('Deadline Proyek RPL', 'Selesaikan proyek ujian RPL sebelum deadline', 1, 1, 'IN_PROGRESS'),
-- ('Belajar Spring Framework', 'Pelajari konsep DI dan IoC di Spring', 0, 1, 'TODO'),
-- ('Balas Email', 'Email dari dosen mengenai bimbingan', 1, 0, 'TODO'),
-- ('Update Social Media', 'Post foto liburan kemarin', 0, 0, 'TODO');
