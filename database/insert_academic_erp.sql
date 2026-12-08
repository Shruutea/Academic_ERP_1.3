-- =====================================================================
-- insert_academic_erp.sql : sample data
-- !! Replace your.student.email@gmail.com with the Gmail you will use as
--    the NORMAL USER (student). The ADMIN email goes in application.properties
--    (app.admin-emails), NOT in this table.
-- =====================================================================
USE academic_erp;

INSERT INTO faculty (faculty_id, employee_code, first_name, last_name, email, title) VALUES
(1, 'EMP1001', 'Ananya', 'Rao',     'ananya.rao@iiitb.example',     'Professor'),
(2, 'EMP1002', 'Vikram', 'Menon',   'vikram.menon@iiitb.example',   'Associate Professor'),
(3, 'EMP1003', 'Priya',  'Sharma',  'priya.sharma@iiitb.example',   'Assistant Professor'),
(4, 'EMP1004', 'Rahul',  'Iyer',    'rahul.iyer@iiitb.example',     'Professor'),
(5, 'EMP1005', 'Meera',  'Kulkarni','meera.kulkarni@iiitb.example', 'Associate Professor');

INSERT INTO course (course_id, course_code, name, description, credits, capacity, faculty_id) VALUES
(1,  'CS501', 'Data Structures and Algorithms', 'Arrays, trees, graphs, sorting, complexity',        4, 60, 1),
(2,  'CS502', 'Discrete Mathematics',           'Logic, sets, combinatorics, graph theory',          4, 60, 4),
(3,  'CS503', 'Operating Systems',              'Processes, scheduling, memory, file systems',       4, 50, 2),
(4,  'CS504', 'Database Systems',               'Relational model, SQL, normalisation, indexing',    4, 50, 3),
(5,  'CS505', 'Computer Networks',              'TCP/IP stack, routing, transport protocols',        4, 40, 2),
(6,  'CS506', 'Machine Learning',               'Regression, classification, model evaluation',      4, 45, 5),
(7,  'CS507', 'Deep Learning',                  'Neural networks, CNNs, RNNs, transformers',         4, 40, 5),
(8,  'CS508', 'Distributed Systems',            'Consistency, consensus, replication',               4, 35, 2),
(9,  'CS509', 'Software Engineering',           'Requirements, design, testing (small seminar)',     2,  2, 3),
(10, 'CS510', 'Compiler Design',                'Lexing, parsing, code generation',                  4, 30, 4),
(11, 'CS511', 'Enterprise Software Development','Spring Boot, REST, ORM, OAuth',                     4, 50, 3);

-- (course, its prerequisite)
INSERT INTO course_prerequisite (course_id, prerequisite_id) VALUES
(3, 1),            -- Operating Systems       needs DSA
(4, 1),            -- Database Systems        needs DSA
(5, 3),            -- Computer Networks       needs Operating Systems
(6, 2),            -- Machine Learning        needs Discrete Maths
(7, 6),            -- Deep Learning           needs Machine Learning
(8, 3), (8, 5),    -- Distributed Systems     needs OS and NetworksS
(10, 1), (10, 2),  -- Compiler Design         needs DSA and Discrete Maths
(11, 4);           -- Enterprise Software Dev needs Database Systems

INSERT INTO student (student_id, roll_number, first_name, last_name, email) VALUES
(1, 'MT2026001', 'Shruti', NULL,     'iamhashtag14@gmail.com'),
(2, 'MT2026002', 'Arjun',  'Nair',   'arjun.nair@iiitb.example'),
(3, 'MT2026003', 'Kavya',  'Reddy',  'kavya.reddy@iiitb.example'),
(4, 'MT2026004', 'Rohan',  'Gupta',  'rohan.gupta@iiitb.example');

-- Arjun and Kavya already took both seats of CS509 -> CS509 is FULL (good for the exception demo).
INSERT INTO student_course (student_id, course_id) VALUES
(2, 1), (2, 2), (2, 3), (2, 9),
(3, 1), (3, 2), (3, 4), (3, 6), (3, 9);
