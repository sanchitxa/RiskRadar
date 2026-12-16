-- RiskRadar : MySQL schema (console project)
-- Run this first, then data.sql
CREATE DATABASE IF NOT EXISTS backlog_db;
USE backlog_db;

CREATE TABLE student (
    reg_no      VARCHAR(15) PRIMARY KEY,
    name        VARCHAR(60) NOT NULL,
    department  VARCHAR(30),
    semester    INT
);

-- Login table. password_hash = SHA-256 hex written by the Java code.
CREATE TABLE users (
    reg_no        VARCHAR(15) PRIMARY KEY,
    password_hash CHAR(64) NOT NULL,
    FOREIGN KEY (reg_no) REFERENCES student(reg_no)
);

CREATE TABLE subject (
    subject_code VARCHAR(10) PRIMARY KEY,
    subject_name VARCHAR(80) NOT NULL,
    course_type  ENUM('THEORY','TP','LAB') NOT NULL,   -- TP = theory + practical
    semester     INT
);

-- One row per student per subject (saving again updates the same row)
CREATE TABLE performance (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    reg_no          VARCHAR(15) NOT NULL,
    subject_code    VARCHAR(10) NOT NULL,
    internal1       DECIMAL(4,1),            -- out of 50 (THEORY / TP)
    internal2       DECIMAL(4,1),            -- out of 50 (THEORY / TP)
    model_practical DECIMAL(4,1),            -- out of 25 (LAB only)
    attendance      DECIMAL(5,2),            -- percent
    internal_total  DECIMAL(4,1),            -- computed: out of 50 (25 for LAB)
    needed_in_exam  INT,                     -- computed: marks required in the external exam
    risk_score      INT,                     -- computed: needed as % of the external maximum
    risk_level      ENUM('LOW','MEDIUM','HIGH'),
    UNIQUE KEY uq_student_subject (reg_no, subject_code),
    FOREIGN KEY (reg_no) REFERENCES student(reg_no),
    FOREIGN KEY (subject_code) REFERENCES subject(subject_code)
);

-- file_path is what the website links to: a relative path like papers/CS3401_2025.pdf
-- or a full https:// link (Google Drive, college portal, ...)
CREATE TABLE past_paper (
    paper_id     INT AUTO_INCREMENT PRIMARY KEY,
    subject_code VARCHAR(10) NOT NULL,
    exam_year    INT NOT NULL,
    file_path    VARCHAR(300) NOT NULL,
    UNIQUE KEY uq_paper (subject_code, exam_year),
    FOREIGN KEY (subject_code) REFERENCES subject(subject_code)
);
