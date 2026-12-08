-- =====================================================================
-- alter_academic_erp.sql : constraints (FK, UNIQUE, CHECK)
-- =====================================================================
USE academic_erp;

-- ---------- faculty ----------
ALTER TABLE faculty
    ADD CONSTRAINT uk_faculty_employee_code UNIQUE (employee_code),
    ADD CONSTRAINT uk_faculty_email UNIQUE (email);

-- ---------- course ----------
ALTER TABLE course
    ADD CONSTRAINT uk_course_code UNIQUE (course_code),
    ADD CONSTRAINT chk_course_credits CHECK (credits > 0),
    ADD CONSTRAINT chk_course_capacity CHECK (capacity > 0),
    ADD CONSTRAINT fk_course_faculty FOREIGN KEY (faculty_id)
        REFERENCES faculty (faculty_id) ON DELETE SET NULL;

-- ---------- course_prerequisite ----------
-- Deleting a course removes it from every prerequisite list (cascade).
ALTER TABLE course_prerequisite
    ADD CONSTRAINT fk_prereq_course FOREIGN KEY (course_id)
        REFERENCES course (course_id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_prereq_prerequisite FOREIGN KEY (prerequisite_id)
        REFERENCES course (course_id) ON DELETE CASCADE;
-- Note: MySQL does not allow a CHECK constraint on a column that is also used
-- in a FK with a referential action, so "course_id <> prerequisite_id"
-- is not added here; no course is ever inserted as its own prerequisite.

-- ---------- student ----------
ALTER TABLE student
    ADD CONSTRAINT uk_student_roll_number UNIQUE (roll_number),
    ADD CONSTRAINT uk_student_email UNIQUE (email);

-- ---------- student_course ----------
ALTER TABLE student_course
    ADD CONSTRAINT uk_student_course UNIQUE (student_id, course_id),
    ADD CONSTRAINT fk_sc_student FOREIGN KEY (student_id)
        REFERENCES student (student_id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_sc_course FOREIGN KEY (course_id)
        REFERENCES course (course_id) ON DELETE CASCADE;
