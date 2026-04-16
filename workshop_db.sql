-- ==========================================================
--   DATABASE INITIALIZATION
-- ==========================================================

CREATE DATABASE IF NOT EXISTS workshop_system;
USE workshop_system;

-- ==========================================================
--   TABLE: users
-- ==========================================================

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('student', 'admin') NOT NULL DEFAULT 'student',
    phone VARCHAR(20),
    email VARCHAR(150),
    program VARCHAR(150)
);

-- ==========================================================
--   TABLE: workshops
-- ==========================================================

CREATE TABLE workshops (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    date DATE,
    time TIME,
    location VARCHAR(255),
    capacity INT,
    total_capacity INT,
    status VARCHAR(50) DEFAULT 'Active'
);

-- ==========================================================
--   TABLE: workshop_requests
-- ==========================================================

CREATE TABLE workshop_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    workshop_id INT NOT NULL,
    status ENUM('Pending', 'Approved', 'Rejected') DEFAULT 'Pending',
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted TINYINT(1) DEFAULT 0,

    -- Foreign Keys
    CONSTRAINT fk_request_student
        FOREIGN KEY (student_id) REFERENCES users(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    CONSTRAINT fk_request_workshop
        FOREIGN KEY (workshop_id) REFERENCES workshops(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- ==========================================================
--   INSERT SAMPLE STUDENTS (10 Students)
-- ==========================================================

INSERT INTO users (username, password, role, phone, email, program) VALUES
('amirul01', 'password123', 'student', '0135123901', 'amirul01@uptm.edu.my', 'Diploma in Information Technology'),
('sarahazmi', 'password123', 'student', '0147221983', 'sarah.azmi@uptm.edu.my', 'Bachelor of Computer Science'),
('hanisyah', 'password123', 'student', '0178324491', 'hani.syah@uptm.edu.my', 'Diploma in Business Management'),
('danialhakim', 'password123', 'student', '0112947653', 'danial.hakim@uptm.edu.my', 'Bachelor of Accounting'),
('nurfarah02', 'password123', 'student', '0185524472', 'farah02@uptm.edu.my', 'Diploma in Graphic Design'),
('jasonlim', 'password123', 'student', '0124497721', 'jason.lim@uptm.edu.my', 'Bachelor in Software Engineering'),
('miraaisyah', 'password123', 'student', '0192235478', 'mira.aisyah@uptm.edu.my', 'Diploma in Human Resource Management'),
('iqbalrashid', 'password123', 'student', '0139982344', 'iqbal.rashid@uptm.edu.my', 'Bachelor of Information Systems'),
('ainnafisah', 'password123', 'student', '0106432287', 'ain.nafisah@uptm.edu.my', 'Diploma in Finance'),
('harith07', 'password123', 'student', '0183345129', 'harith07@uptm.edu.my', 'Bachelor in Multimedia Technology');

-- ==========================================================
--   INSERT SAMPLE WORKSHOPS (5 Workshops)
-- ==========================================================

INSERT INTO workshops (title, description, date, time, location, capacity, total_capacity, status) VALUES
('Creative UI/UX Bootcamp',
 'Hands-on workshop on UI design, wireframing, and prototyping using Figma.',
 '2025-01-15', '10:00:00', 'Lab 3 – UPTM Main Building',
 25, 30, 'Active'),

('Python for Data Analysis',
 'Learn data cleaning, visualization, and basic machine learning using Pandas and Matplotlib.',
 '2025-02-05', '09:30:00', 'Computer Lab 1',
 20, 25, 'Active'),

('Digital Marketing Fundamentals',
 'Introduction to SEO, content strategy, advertisement tools, Google Ads and analytics for beginners.',
 '2025-03-12', '14:00:00', 'Seminar Room 2',
 35, 40, 'Active'),

('Java Programming Essentials',
 'Beginner-friendly Java workshop covering OOP, exception handling, and JavaFX GUI development.',
 '2025-04-20', '13:00:00', 'Lab 5 – IT Department',
 28, 30, 'Active'),

('Cybersecurity Awareness Training',
 'Training on cybersecurity threats, phishing simulation, password hygiene, and network security basics.',
 '2025-05-10', '11:00:00', 'Auditorium Hall A',
 50, 60, 'Active');

-- END OF FILE
