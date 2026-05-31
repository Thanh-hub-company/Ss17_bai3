-- ============================================================
--  LIBRARY DATABASE SETUP
--  Database: MySQL
-- ============================================================

-- Tạo và chọn database
CREATE DATABASE IF NOT EXISTS library_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE library_db;

-- ============================================================
-- TẠO BẢNG books
-- ============================================================
DROP TABLE IF EXISTS books;

CREATE TABLE books (
    id             INT            PRIMARY KEY AUTO_INCREMENT,
    title          VARCHAR(255)   NOT NULL,
    author         VARCHAR(255)   NOT NULL,
    published_year YEAR           NOT NULL,
    price          DECIMAL(10,2)  NOT NULL,
    -- Ngăn trùng lặp: cùng tên + cùng tác giả
    UNIQUE KEY uq_title_author (title, author)
);

-- ============================================================
-- Dữ liệu mẫu
-- ============================================================
INSERT INTO books (title, author, published_year, price) VALUES
('Lập Trình Java Căn Bản',   'Nguyễn Văn A',  2020, 120000.00),
('Clean Code',                'Robert C. Martin', 2008, 350000.00),
('Design Patterns',           'Gang of Four',  1994, 420000.00),
('Đắc Nhân Tâm',              'Dale Carnegie', 1936,  95000.00),
('The Pragmatic Programmer',  'Andrew Hunt',   1999, 380000.00);
