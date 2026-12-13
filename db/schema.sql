-- Schema for the Smart City (scm) web app.
-- Reconstructed from the servlets in src/java: they insert positionally
-- (`insert into <table> values(...)`), so column ORDER must match.

CREATE DATABASE IF NOT EXISTS se_project;
USE se_project;

-- register_succ / login_succ
CREATE TABLE IF NOT EXISTS register (
    uname VARCHAR(100) UNIQUE,   -- users can log in with username or email
    email VARCHAR(150) PRIMARY KEY,
    pass  VARCHAR(255)    -- PBKDF2 hash (see src/java/Passwords.java), never the plain password
);
-- Databases created before hashing: make room for the hash
ALTER TABLE register MODIFY pass VARCHAR(255);

-- education servlet (school admission form)
CREATE TABLE IF NOT EXISTS schools (
    stu_name   VARCHAR(100),
    stu_father VARCHAR(100),
    stu_email  VARCHAR(150),
    stu_dob    VARCHAR(20),
    stu_class  VARCHAR(50),
    stu_school VARCHAR(150)
);

-- colleges servlet (college admission form)
CREATE TABLE IF NOT EXISTS colleges (
    stu_name    VARCHAR(100),
    stu_father  VARCHAR(100),
    stu_email   VARCHAR(150),
    stu_dob     VARCHAR(20),
    stu_class   VARCHAR(50),
    stu_college VARCHAR(150)
);

-- hospital servlet (insert is currently commented out in hospital.java)
CREATE TABLE IF NOT EXISTS hospitals (
    pat_name     VARCHAR(100),
    pat_disease  VARCHAR(150),
    pat_mobile   VARCHAR(20),
    pat_dob      VARCHAR(20),
    pat_symptoms VARCHAR(255),
    pat_hospital VARCHAR(150)
);
