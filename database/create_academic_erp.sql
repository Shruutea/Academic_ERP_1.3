-- =====================================================================
-- Academic ERP - 1.3 Student Course Selection
-- create_academic_erp.sql : database + tables (primary keys only)
-- Foreign keys / unique / check constraints are added in alter_academic_erp.sql
-- Run order: create -> alter -> insert
-- =====================================================================

CREATE DATABASE IF NOT EXISTS academic_erp;
USE academic_erp;

CREATE TABLE faculty (
    faculty_id     BIGINT       NOT NULL AUTO_INCREMENT,
    employee_code  VARCHAR(20)  NOT NULL,
    first_name     VARCHAR(50)  NOT NULL,
    last_name      VARCHAR(50),
    email          VARCHAR(100) NOT NULL,
    title          VARCHAR(50),
    PRIMARY KEY (faculty_id)
);

CREATE TABLE course (
    course_id    BIGINT       NOT NULL AUTO_INCREMENT,
    course_code  VARCHAR(20)  NOT NULL,
    name         VARCHAR(100) NOT NULL,
    description  VARCHAR(500),
    credits      INT          NOT NULL,
    capacity     INT          NOT NULL,
    faculty_id   BIGINT,
    PRIMARY KEY (course_id)
);

-- Self-referencing many-to-many: course_id needs prerequisite_id
CREATE TABLE course_prerequisite (
    course_id        BIGINT NOT NULL,
    prerequisite_id  BIGINT NOT NULL,
    PRIMARY KEY (course_id, prerequisite_id)
);

CREATE TABLE student (
    student_id   BIGINT       NOT NULL AUTO_INCREMENT,
    roll_number  VARCHAR(20)  NOT NULL,
    first_name   VARCHAR(50)  NOT NULL,
    last_name    VARCHAR(50),
    email        VARCHAR(100) NOT NULL,
    PRIMARY KEY (student_id)
);

-- Association table: one row per (student, selected course)
CREATE TABLE student_course (
    id           BIGINT   NOT NULL AUTO_INCREMENT,
    student_id   BIGINT   NOT NULL,
    course_id    BIGINT   NOT NULL,
    selected_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);
