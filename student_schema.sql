-- Simple Student Database Schema

DROP DATABASE IF EXISTS student_db;
CREATE DATABASE student_db;
USE student_db;

-- Students table
CREATE TABLE students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    age INT,
    INDEX idx_email (email)
);

-- Courses table
CREATE TABLE courses (
    id INT PRIMARY KEY AUTO_INCREMENT,
    course_name VARCHAR(100) NOT NULL,
    credits INT NOT NULL
);

-- Enrollments (Many-to-Many join table)
CREATE TABLE enrollments (
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE,
    grade VARCHAR(2),
    PRIMARY KEY (student_id, course_id),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);

-- Insert sample data
INSERT INTO students (name, email, age) VALUES 
('Alice Johnson', 'alice@school.edu', 20),
('Bob Smith', 'bob@school.edu', 22),
('Carol White', 'carol@school.edu', 21);

INSERT INTO courses (course_name, credits) VALUES
('Database Systems', 3),
('Web Development', 4),
('Data Structures', 3);

INSERT INTO enrollments (student_id, course_id, enrollment_date, grade) VALUES
(1, 1, '2024-09-01', 'A'),
(1, 2, '2024-09-01', 'B'),
(2, 1, '2024-09-01', 'A'),
(3, 3, '2024-09-01', 'B');
