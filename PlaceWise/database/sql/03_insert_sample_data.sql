-- ============================================================================
-- PlaceWise Sample Data Insertion Script
-- Smart Student Placement & Eligibility Management System
-- File: 03_insert_sample_data.sql
-- Description: Inserts comprehensive sample data for development and testing
-- ============================================================================

USE placewise_db;

-- Disable foreign key checks for bulk insert performance
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================================
-- 1. INSERT ADMIN USERS
-- ============================================================================
-- Password 'admin123' => BCrypt hash: $2a$10$rDkPvvAFV6GgJjXpYWYqROalCOcKf.0MPx6W4UMyz5vF.hJlGOery
INSERT INTO users (email, password_hash, role, is_active, last_login) VALUES
('admin@placewise.com', '$2a$10$rDkPvvAFV6GgJjXpYWYqROalCOcKf.0MPx6W4UMyz5vF.hJlGOery', 'ADMIN', TRUE, NOW()),
('placement.head@chitkara.edu.in', '$2a$10$rDkPvvAFV6GgJjXpYWYqROalCOcKf.0MPx6W4UMyz5vF.hJlGOery', 'ADMIN', TRUE, NOW());

-- ============================================================================
-- 2. INSERT STUDENT USERS
-- ============================================================================
-- Password 'student123' => BCrypt hash: $2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG
INSERT INTO users (email, password_hash, role, is_active, last_login) VALUES
('aarav.sharma@chitkara.edu.in',    '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NOW()),
('priya.patel@chitkara.edu.in',     '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NOW()),
('rohan.gupta@chitkara.edu.in',     '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NOW()),
('ananya.singh@chitkara.edu.in',    '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NOW()),
('vikram.reddy@chitkara.edu.in',    '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NOW()),
('neha.kapoor@chitkara.edu.in',     '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NOW()),
('arjun.mehta@chitkara.edu.in',     '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NULL),
('kavya.nair@chitkara.edu.in',      '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NULL),
('rahul.verma@chitkara.edu.in',     '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NOW()),
('simran.kaur@chitkara.edu.in',     '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NOW()),
('dev.malhotra@chitkara.edu.in',    '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NULL),
('pooja.rao@chitkara.edu.in',       '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NULL),
('amit.kumar@chitkara.edu.in',      '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NOW()),
('ishita.joshi@chitkara.edu.in',    '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', TRUE, NULL),
('karan.thakur@chitkara.edu.in',    '$2a$10$EqKcp1WFKfM3P3Wily4PPui4tYKFnFAjDPQYAhdMFMwPR8AUpkCKG', 'STUDENT', FALSE, NULL);

-- ============================================================================
-- 3. INSERT STUDENT PROFILES
-- ============================================================================
-- user_ids 3-17 correspond to students (admin users are 1-2)
INSERT INTO students (user_id, full_name, registration_number, phone, university, branch, graduation_year, cgpa, active_backlogs, technical_skills, projects, certifications, profile_completion) VALUES
(3,  'Aarav Sharma',     'CU2021CSE001', '9876543201', 'Chitkara University', 'CSE', 2026, 9.20, 0,
     'Java, Python, React, Spring Boot, SQL, AWS, Docker',
     'E-Commerce Platform (Spring Boot + React), Chat Application (WebSocket), ML-based Recommendation System',
     'AWS Certified Cloud Practitioner, Oracle Java SE 11', 95),

(4,  'Priya Patel',      'CU2021CSE002', '9876543202', 'Chitkara University', 'CSE', 2026, 8.80, 0,
     'Python, Django, JavaScript, Node.js, MongoDB, Machine Learning, TensorFlow',
     'Sentiment Analysis Tool (NLP), Student Portal (Django), Image Classifier (CNN)',
     'Google TensorFlow Developer Certificate, Python PCEP', 90),

(5,  'Rohan Gupta',      'CU2021IT001',  '9876543203', 'Chitkara University', 'IT',  2026, 7.50, 0,
     'Java, JavaScript, Angular, SQL, Git, Linux',
     'Library Management System (Java), Portfolio Website (Angular), REST API Toolkit',
     'None', 70),

(6,  'Ananya Singh',     'CU2021CSE003', '9876543204', 'Chitkara University', 'CSE', 2026, 9.50, 0,
     'C++, Python, Data Structures, Algorithms, Machine Learning, SQL, Kubernetes',
     'Competitive Programming Judge (C++), Distributed Cache System, Fraud Detection ML Model',
     'Google Cloud Associate, LeetCode Knight (2100+ rating)', 98),

(7,  'Vikram Reddy',     'CU2021ECE001', '9876543205', 'Chitkara University', 'ECE', 2026, 7.20, 1,
     'C, Embedded C, MATLAB, Python, IoT, Arduino',
     'Smart Home Automation (IoT), Signal Processing Toolkit, Drone Controller',
     'Certified LabVIEW Associate Developer', 65),

(8,  'Neha Kapoor',      'CU2021IT002',  '9876543206', 'Chitkara University', 'IT',  2026, 8.50, 0,
     'Java, Spring Boot, React, SQL, MongoDB, Docker, Kubernetes, REST API',
     'Microservices Architecture Demo, Online Banking System, Task Management App',
     'AWS Solutions Architect Associate, Docker Certified Associate', 92),

(9,  'Arjun Mehta',      'CU2021CSE004', '9876543207', 'Chitkara University', 'CSE', 2026, 8.00, 0,
     'Python, Django, React, PostgreSQL, Git, CI/CD',
     'Social Media Analytics Dashboard, Blog Platform (Django + React)',
     'GitHub Campus Expert', 75),

(10, 'Kavya Nair',       'CU2022IT003',  '9876543208', 'Chitkara University', 'IT',  2026, 7.80, 0,
     'JavaScript, Node.js, Express, React, MongoDB, HTML/CSS',
     'Real-Time Chat App (Socket.io), Weather Dashboard, URL Shortener',
     'MongoDB Certified Developer', 72),

(11, 'Rahul Verma',      'CU2021ME001',  '9876543209', 'Chitkara University', 'ME',  2026, 6.50, 2,
     'Python, MATLAB, AutoCAD, SolidWorks, SQL',
     'CAD Drawing Automation Script, Thermal Analysis Simulation',
     'None', 50),

(12, 'Simran Kaur',      'CU2021CSE005', '9876543210', 'Chitkara University', 'CSE', 2026, 8.90, 0,
     'Java, Python, C++, SQL, React, Angular, Node.js, AWS, Machine Learning',
     'AI Resume Parser, Full-Stack E-Learning Platform, Real-Time Stock Tracker',
     'AWS Certified Developer Associate, Google Cloud Professional Data Engineer', 96),

(13, 'Dev Malhotra',     'CU2022CSE006', '9876543211', 'Chitkara University', 'CSE', 2026, 7.00, 1,
     'Java, C++, SQL, Git, Data Structures',
     'Student Attendance System (Java), Simple Calculator App',
     'None', 55),

(14, 'Pooja Rao',        'CU2022ECE002', '9876543212', 'Chitkara University', 'ECE', 2026, 8.30, 0,
     'Python, C, MATLAB, Machine Learning, Arduino, IoT',
     'Voice-Controlled Robot, Smart Agriculture Monitor (IoT), EEG Signal Classifier',
     'Coursera Machine Learning Specialization', 78),

(15, 'Amit Kumar',       'CU2021EE001',  '9876543213', 'Chitkara University', 'EE',  2026, 6.00, 2,
     'C, Python, MATLAB, SQL',
     'Power Distribution Simulator, Basic Website (HTML/CSS)',
     'None', 40),

(16, 'Ishita Joshi',     'CU2022IT004',  '9876543214', 'Chitkara University', 'IT',  2026, 8.60, 0,
     'JavaScript, TypeScript, React, Next.js, Node.js, GraphQL, MongoDB',
     'E-Commerce Store (Next.js), GraphQL API Gateway, Progressive Web App',
     'Meta Front-End Developer Professional Certificate', 85),

(17, 'Karan Thakur',     'CU2021CSE007', '9876543215', 'Chitkara University', 'CSE', 2026, 6.80, 1,
     'Java, Python, SQL, HTML/CSS',
     'Simple Blog (Flask), To-Do List App',
     'None', 45);

-- ============================================================================
-- 4. INSERT COMPANIES
-- ============================================================================
INSERT INTO companies (name, industry, website, logo_path, description, headquarters, is_active) VALUES
('Google',    'Technology',   'https://careers.google.com',    '/logos/google.png',
 'Google LLC is an American multinational technology company focusing on search engine technology, online advertising, cloud computing, computer software, quantum computing, and artificial intelligence.',
 'Mountain View, CA, USA', TRUE),

('Microsoft', 'Technology',   'https://careers.microsoft.com', '/logos/microsoft.png',
 'Microsoft Corporation is an American multinational technology corporation producing computer software, consumer electronics, personal computers, and related services.',
 'Redmond, WA, USA', TRUE),

('TCS',       'IT Services',  'https://www.tcs.com/careers',   '/logos/tcs.png',
 'Tata Consultancy Services Limited is an Indian multinational information technology services and consulting company.',
 'Mumbai, India', TRUE),

('Infosys',   'IT Services',  'https://www.infosys.com/careers', '/logos/infosys.png',
 'Infosys Limited is an Indian multinational information technology company providing business consulting, information technology and outsourcing services.',
 'Bengaluru, India', TRUE),

('Amazon',    'Technology',   'https://www.amazon.jobs',       '/logos/amazon.png',
 'Amazon.com, Inc. is an American multinational technology company focusing on e-commerce, cloud computing, online advertising, digital streaming, and artificial intelligence.',
 'Seattle, WA, USA', TRUE),

('Wipro',     'IT Services',  'https://careers.wipro.com',     '/logos/wipro.png',
 'Wipro Limited is an Indian multinational corporation providing information technology, consulting and business process services.',
 'Bengaluru, India', TRUE),

('Deloitte',  'Consulting',   'https://www2.deloitte.com/careers', '/logos/deloitte.png',
 'Deloitte Touche Tohmatsu Limited is a British multinational professional services network. Deloitte is one of the Big Four accounting organizations.',
 'London, UK', TRUE),

('Flipkart',  'E-Commerce',   'https://www.flipkartcareers.com', '/logos/flipkart.png',
 'Flipkart is an Indian e-commerce company headquartered in Bengaluru, Karnataka, India. Founded by Sachin Bansal and Binny Bansal.',
 'Bengaluru, India', TRUE);

-- ============================================================================
-- 5. INSERT PLACEMENT DRIVES
-- ============================================================================
INSERT INTO placement_drives (company_id, job_role, job_description, package_lpa, job_location, min_cgpa, max_backlogs, eligible_branches, graduation_year, ats_min_score, application_deadline, max_positions, drive_date, is_active, status) VALUES

-- Drive 1: Google SDE (high bar)
(1, 'Software Development Engineer',
 'Design, develop, test, deploy, maintain, and improve software. Work on projects critical to Google''s needs with opportunities to learn and develop.',
 25.00, 'Bengaluru, India', 8.00, 0, 'CSE,IT', 2026, 80,
 DATE_ADD(NOW(), INTERVAL 30 DAY), 5, DATE_ADD(NOW(), INTERVAL 45 DAY),
 TRUE, 'UPCOMING'),

-- Drive 2: Microsoft SDE
(2, 'Software Engineer',
 'As a Software Engineer at Microsoft, you will be part of the team that builds the next-generation cloud, AI, and enterprise products.',
 22.00, 'Hyderabad, India', 7.50, 0, 'CSE,IT,ECE', 2026, 75,
 DATE_ADD(NOW(), INTERVAL 25 DAY), 8, DATE_ADD(NOW(), INTERVAL 40 DAY),
 TRUE, 'UPCOMING'),

-- Drive 3: TCS Digital (mass hiring)
(3, 'Systems Engineer - Digital',
 'Join TCS Digital and work on cutting-edge projects in cloud, AI/ML, IoT, and blockchain across diverse industry domains.',
 7.00, 'Pan India', 6.00, 0, 'CSE,IT,ECE,EE,ME', 2026, 60,
 DATE_ADD(NOW(), INTERVAL 15 DAY), 50, DATE_ADD(NOW(), INTERVAL 20 DAY),
 TRUE, 'UPCOMING'),

-- Drive 4: Infosys Power Programmer
(4, 'Power Programmer',
 'The Power Programmer role at Infosys is for high-caliber engineering graduates who work on advanced software development projects.',
 9.50, 'Pune, India', 7.00, 0, 'CSE,IT', 2026, 65,
 DATE_ADD(NOW(), INTERVAL 20 DAY), 15, DATE_ADD(NOW(), INTERVAL 35 DAY),
 TRUE, 'UPCOMING'),

-- Drive 5: Amazon SDE Intern (2026 batch)
(5, 'SDE Intern',
 'Work on real-world projects alongside Amazon engineers. Gain hands-on experience with distributed systems and scalable solutions.',
 15.00, 'Bengaluru, India', 7.50, 0, 'CSE,IT', 2026, 70,
 DATE_ADD(NOW(), INTERVAL 40 DAY), 10, DATE_ADD(NOW(), INTERVAL 55 DAY),
 TRUE, 'UPCOMING'),

-- Drive 6: Wipro Elite (mass hiring)
(6, 'Project Engineer - Elite',
 'Join Wipro as a Project Engineer in the Elite track. Work on enterprise software solutions across multiple technology domains.',
 5.50, 'Pan India', 6.00, 1, 'CSE,IT,ECE,EE,ME', 2026, 55,
 DATE_ADD(NOW(), INTERVAL 10 DAY), 100, DATE_ADD(NOW(), INTERVAL 15 DAY),
 TRUE, 'ONGOING'),

-- Drive 7: Deloitte Analyst
(7, 'Analyst - Technology Consulting',
 'As an Analyst in Deloitte''s Technology Consulting practice, you will help clients solve complex business challenges using technology.',
 8.00, 'Mumbai, India', 7.00, 0, 'CSE,IT,ECE', 2026, 65,
 DATE_ADD(NOW(), INTERVAL 18 DAY), 12, DATE_ADD(NOW(), INTERVAL 30 DAY),
 TRUE, 'UPCOMING'),

-- Drive 8: Flipkart SDE
(8, 'Software Development Engineer',
 'Build scalable, high-performance systems for India''s leading e-commerce platform. Work on recommendation engines, search, and logistics.',
 18.00, 'Bengaluru, India', 7.50, 0, 'CSE,IT', 2026, 75,
 DATE_ADD(NOW(), INTERVAL 22 DAY), 6, DATE_ADD(NOW(), INTERVAL 38 DAY),
 TRUE, 'UPCOMING'),

-- Drive 9: Google Cloud Engineer (2026)
(1, 'Cloud Engineer',
 'Help customers design, build, and operate cloud infrastructure. Work with Google Cloud Platform products and services.',
 20.00, 'Pune, India', 8.00, 0, 'CSE,IT', 2026, 78,
 DATE_ADD(NOW(), INTERVAL 50 DAY), 4, DATE_ADD(NOW(), INTERVAL 65 DAY),
 TRUE, 'UPCOMING'),

-- Drive 10: TCS Ninja (completed drive for historical data)
(3, 'Systems Engineer - Ninja',
 'Entry-level engineering role at TCS for graduates who want to build a career in IT services and consulting.',
 3.60, 'Pan India', 5.50, 2, 'CSE,IT,ECE,EE,ME', 2026, 50,
 DATE_SUB(NOW(), INTERVAL 30 DAY), 200, DATE_SUB(NOW(), INTERVAL 15 DAY),
 FALSE, 'COMPLETED');

-- ============================================================================
-- 6. INSERT SKILLS (Master List)
-- ============================================================================
INSERT INTO skills (name, category) VALUES
('Java',              'Programming Language'),
('Python',            'Programming Language'),
('C++',               'Programming Language'),
('JavaScript',        'Programming Language'),
('React',             'Framework'),
('Angular',           'Framework'),
('Node.js',           'Framework'),
('SQL',               'Database'),
('MongoDB',           'Database'),
('AWS',               'Cloud'),
('Docker',            'DevOps'),
('Kubernetes',        'DevOps'),
('Git',               'Tool'),
('Linux',             'Operating System'),
('Spring Boot',       'Framework'),
('Django',            'Framework'),
('Machine Learning',  'AI/ML'),
('Data Structures',   'Core CS'),
('REST API',          'Architecture'),
('HTML/CSS',          'Web');

-- ============================================================================
-- 7. INSERT STUDENT SKILLS (varied proficiency levels)
-- ============================================================================
-- Student 1: Aarav Sharma (CSE, 9.2 CGPA - top performer)
INSERT INTO student_skills (student_id, skill_id, proficiency_level) VALUES
(1, 1, 'EXPERT'),      -- Java
(1, 2, 'ADVANCED'),    -- Python
(1, 5, 'ADVANCED'),    -- React
(1, 15, 'EXPERT'),     -- Spring Boot
(1, 8, 'ADVANCED'),    -- SQL
(1, 10, 'INTERMEDIATE'), -- AWS
(1, 11, 'INTERMEDIATE'), -- Docker
(1, 18, 'ADVANCED'),   -- Data Structures
(1, 19, 'EXPERT');      -- REST API

-- Student 2: Priya Patel (CSE, 8.8 CGPA - ML focus)
INSERT INTO student_skills (student_id, skill_id, proficiency_level) VALUES
(2, 2, 'EXPERT'),      -- Python
(2, 16, 'ADVANCED'),   -- Django
(2, 4, 'INTERMEDIATE'), -- JavaScript
(2, 7, 'INTERMEDIATE'), -- Node.js
(2, 9, 'ADVANCED'),    -- MongoDB
(2, 17, 'ADVANCED'),   -- Machine Learning
(2, 8, 'INTERMEDIATE'); -- SQL

-- Student 3: Rohan Gupta (IT, 7.5 CGPA)
INSERT INTO student_skills (student_id, skill_id, proficiency_level) VALUES
(3, 1, 'INTERMEDIATE'), -- Java
(3, 4, 'INTERMEDIATE'), -- JavaScript
(3, 6, 'INTERMEDIATE'), -- Angular
(3, 8, 'INTERMEDIATE'), -- SQL
(3, 13, 'INTERMEDIATE'), -- Git
(3, 14, 'BEGINNER');    -- Linux

-- Student 4: Ananya Singh (CSE, 9.5 CGPA - top performer)
INSERT INTO student_skills (student_id, skill_id, proficiency_level) VALUES
(4, 3, 'EXPERT'),      -- C++
(4, 2, 'ADVANCED'),    -- Python
(4, 18, 'EXPERT'),     -- Data Structures
(4, 17, 'ADVANCED'),   -- Machine Learning
(4, 8, 'ADVANCED'),    -- SQL
(4, 12, 'INTERMEDIATE'), -- Kubernetes
(4, 1, 'INTERMEDIATE'); -- Java

-- Student 5: Vikram Reddy (ECE, 7.2, 1 backlog)
INSERT INTO student_skills (student_id, skill_id, proficiency_level) VALUES
(5, 2, 'BEGINNER'),    -- Python
(5, 14, 'INTERMEDIATE'); -- Linux

-- Student 6: Neha Kapoor (IT, 8.5 CGPA - full stack)
INSERT INTO student_skills (student_id, skill_id, proficiency_level) VALUES
(6, 1, 'ADVANCED'),    -- Java
(6, 15, 'ADVANCED'),   -- Spring Boot
(6, 5, 'ADVANCED'),    -- React
(6, 8, 'ADVANCED'),    -- SQL
(6, 9, 'INTERMEDIATE'), -- MongoDB
(6, 11, 'ADVANCED'),   -- Docker
(6, 12, 'INTERMEDIATE'), -- Kubernetes
(6, 19, 'ADVANCED');    -- REST API

-- Student 7: Arjun Mehta (CSE, 8.0 - 2026 batch)
INSERT INTO student_skills (student_id, skill_id, proficiency_level) VALUES
(7, 2, 'ADVANCED'),    -- Python
(7, 16, 'ADVANCED'),   -- Django
(7, 5, 'INTERMEDIATE'), -- React
(7, 8, 'INTERMEDIATE'), -- SQL
(7, 13, 'ADVANCED');    -- Git

-- Student 8: Kavya Nair (IT, 7.8 - 2026 batch)
INSERT INTO student_skills (student_id, skill_id, proficiency_level) VALUES
(8, 4, 'ADVANCED'),    -- JavaScript
(8, 7, 'ADVANCED'),    -- Node.js
(8, 5, 'INTERMEDIATE'), -- React
(8, 9, 'INTERMEDIATE'), -- MongoDB
(8, 20, 'ADVANCED');    -- HTML/CSS

-- Student 10: Simran Kaur (CSE, 8.9 CGPA)
INSERT INTO student_skills (student_id, skill_id, proficiency_level) VALUES
(10, 1, 'EXPERT'),     -- Java
(10, 2, 'ADVANCED'),   -- Python
(10, 3, 'ADVANCED'),   -- C++
(10, 8, 'ADVANCED'),   -- SQL
(10, 5, 'ADVANCED'),   -- React
(10, 6, 'INTERMEDIATE'), -- Angular
(10, 7, 'INTERMEDIATE'), -- Node.js
(10, 10, 'INTERMEDIATE'), -- AWS
(10, 17, 'INTERMEDIATE'); -- Machine Learning

-- Student 14: Ishita Joshi (IT, 8.6 - 2026 batch)
INSERT INTO student_skills (student_id, skill_id, proficiency_level) VALUES
(14, 4, 'EXPERT'),     -- JavaScript
(14, 5, 'EXPERT'),     -- React
(14, 7, 'ADVANCED'),   -- Node.js
(14, 9, 'ADVANCED'),   -- MongoDB
(14, 20, 'ADVANCED');   -- HTML/CSS

-- ============================================================================
-- 8. INSERT DRIVE SKILLS (required skills for each drive)
-- ============================================================================
-- Drive 1: Google SDE
INSERT INTO drive_skills (drive_id, skill_id, is_mandatory) VALUES
(1, 18, TRUE),  -- Data Structures (mandatory)
(1, 1, FALSE),  -- Java
(1, 2, FALSE),  -- Python
(1, 3, FALSE),  -- C++
(1, 8, TRUE),   -- SQL (mandatory)
(1, 11, FALSE), -- Docker
(1, 12, FALSE); -- Kubernetes

-- Drive 2: Microsoft SDE
INSERT INTO drive_skills (drive_id, skill_id, is_mandatory) VALUES
(2, 18, TRUE),  -- Data Structures
(2, 1, FALSE),  -- Java
(2, 3, FALSE),  -- C++
(2, 2, FALSE),  -- Python
(2, 10, FALSE); -- AWS

-- Drive 3: TCS Digital
INSERT INTO drive_skills (drive_id, skill_id, is_mandatory) VALUES
(3, 1, FALSE),  -- Java
(3, 2, FALSE),  -- Python
(3, 8, TRUE),   -- SQL
(3, 13, FALSE); -- Git

-- Drive 4: Infosys Power Programmer
INSERT INTO drive_skills (drive_id, skill_id, is_mandatory) VALUES
(4, 1, TRUE),   -- Java
(4, 8, TRUE),   -- SQL
(4, 18, TRUE),  -- Data Structures
(4, 2, FALSE);  -- Python

-- Drive 5: Amazon SDE Intern
INSERT INTO drive_skills (drive_id, skill_id, is_mandatory) VALUES
(5, 18, TRUE),  -- Data Structures
(5, 1, FALSE),  -- Java
(5, 2, FALSE),  -- Python
(5, 8, TRUE),   -- SQL
(5, 10, FALSE); -- AWS

-- Drive 6: Wipro Elite
INSERT INTO drive_skills (drive_id, skill_id, is_mandatory) VALUES
(6, 8, TRUE),   -- SQL
(6, 1, FALSE),  -- Java
(6, 2, FALSE);  -- Python

-- Drive 7: Deloitte Analyst
INSERT INTO drive_skills (drive_id, skill_id, is_mandatory) VALUES
(7, 8, TRUE),   -- SQL
(7, 2, FALSE),  -- Python
(7, 1, FALSE);  -- Java

-- Drive 8: Flipkart SDE
INSERT INTO drive_skills (drive_id, skill_id, is_mandatory) VALUES
(8, 1, TRUE),   -- Java
(8, 18, TRUE),  -- Data Structures
(8, 8, TRUE),   -- SQL
(8, 15, FALSE), -- Spring Boot
(8, 11, FALSE); -- Docker

-- Drive 9: Google Cloud Engineer
INSERT INTO drive_skills (drive_id, skill_id, is_mandatory) VALUES
(9, 10, TRUE),  -- AWS/Cloud
(9, 11, TRUE),  -- Docker
(9, 12, TRUE),  -- Kubernetes
(9, 14, FALSE), -- Linux
(9, 2, FALSE);  -- Python

-- Drive 10: TCS Ninja (completed)
INSERT INTO drive_skills (drive_id, skill_id, is_mandatory) VALUES
(10, 8, FALSE), -- SQL
(10, 1, FALSE); -- Java

-- ============================================================================
-- 9. INSERT DRIVE KEYWORDS (ATS keywords per drive)
-- ============================================================================
-- Drive 1: Google SDE
INSERT INTO drive_keywords (drive_id, keyword, weight, category) VALUES
(1, 'Data Structures',    1.50, 'TECHNICAL'),
(1, 'Algorithms',         1.50, 'TECHNICAL'),
(1, 'System Design',      1.30, 'TECHNICAL'),
(1, 'Distributed Systems', 1.20, 'TECHNICAL'),
(1, 'Java',               1.00, 'TECHNICAL'),
(1, 'Python',             1.00, 'TECHNICAL'),
(1, 'C++',                1.00, 'TECHNICAL'),
(1, 'SQL',                0.80, 'TECHNICAL'),
(1, 'Cloud Computing',    0.80, 'TECHNICAL'),
(1, 'Kubernetes',         0.70, 'TOOL'),
(1, 'Docker',             0.70, 'TOOL'),
(1, 'Problem Solving',    1.00, 'SOFT_SKILL'),
(1, 'Team Collaboration', 0.80, 'SOFT_SKILL'),
(1, 'REST API',           0.80, 'TECHNICAL'),
(1, 'Git',                0.50, 'TOOL');

-- Drive 2: Microsoft SDE
INSERT INTO drive_keywords (drive_id, keyword, weight, category) VALUES
(2, 'Data Structures',    1.50, 'TECHNICAL'),
(2, 'Algorithms',         1.50, 'TECHNICAL'),
(2, 'Object-Oriented',    1.20, 'TECHNICAL'),
(2, 'C++',                1.00, 'TECHNICAL'),
(2, 'C#',                 1.00, 'TECHNICAL'),
(2, 'Java',               1.00, 'TECHNICAL'),
(2, 'Python',             1.00, 'TECHNICAL'),
(2, 'Azure',              0.80, 'TOOL'),
(2, 'Cloud Computing',    0.80, 'TECHNICAL'),
(2, 'SQL',                0.80, 'TECHNICAL'),
(2, 'Communication',      0.80, 'SOFT_SKILL'),
(2, 'Problem Solving',    1.00, 'SOFT_SKILL'),
(2, 'Git',                0.50, 'TOOL');

-- Drive 3: TCS Digital
INSERT INTO drive_keywords (drive_id, keyword, weight, category) VALUES
(3, 'Java',               1.00, 'TECHNICAL'),
(3, 'Python',             1.00, 'TECHNICAL'),
(3, 'SQL',                1.20, 'TECHNICAL'),
(3, 'Cloud',              0.80, 'TECHNICAL'),
(3, 'Agile',              0.80, 'OTHER'),
(3, 'Git',                0.60, 'TOOL'),
(3, 'Data Structures',    1.00, 'TECHNICAL'),
(3, 'Communication',      0.80, 'SOFT_SKILL'),
(3, 'Team Work',          0.80, 'SOFT_SKILL');

-- Drive 4: Infosys Power Programmer
INSERT INTO drive_keywords (drive_id, keyword, weight, category) VALUES
(4, 'Java',               1.50, 'TECHNICAL'),
(4, 'Data Structures',    1.30, 'TECHNICAL'),
(4, 'Algorithms',         1.30, 'TECHNICAL'),
(4, 'SQL',                1.00, 'TECHNICAL'),
(4, 'Python',             1.00, 'TECHNICAL'),
(4, 'Spring Boot',        0.80, 'FRAMEWORK'),
(4, 'REST API',           0.80, 'TECHNICAL'),
(4, 'Microservices',      0.70, 'TECHNICAL'),
(4, 'Git',                0.50, 'TOOL'),
(4, 'Problem Solving',    1.00, 'SOFT_SKILL');

-- Drive 5: Amazon SDE Intern
INSERT INTO drive_keywords (drive_id, keyword, weight, category) VALUES
(5, 'Data Structures',    1.50, 'TECHNICAL'),
(5, 'Algorithms',         1.50, 'TECHNICAL'),
(5, 'Java',               1.00, 'TECHNICAL'),
(5, 'Python',             1.00, 'TECHNICAL'),
(5, 'SQL',                1.00, 'TECHNICAL'),
(5, 'AWS',                1.20, 'TOOL'),
(5, 'Distributed Systems', 0.80, 'TECHNICAL'),
(5, 'Problem Solving',    1.00, 'SOFT_SKILL'),
(5, 'Leadership',         0.80, 'SOFT_SKILL');

-- Drive 6: Wipro Elite
INSERT INTO drive_keywords (drive_id, keyword, weight, category) VALUES
(6, 'Java',               1.00, 'TECHNICAL'),
(6, 'SQL',                1.00, 'TECHNICAL'),
(6, 'Python',             0.80, 'TECHNICAL'),
(6, 'HTML',               0.60, 'TECHNICAL'),
(6, 'CSS',                0.60, 'TECHNICAL'),
(6, 'Communication',      1.00, 'SOFT_SKILL'),
(6, 'Team Work',          1.00, 'SOFT_SKILL');

-- Drive 7: Deloitte Analyst
INSERT INTO drive_keywords (drive_id, keyword, weight, category) VALUES
(7, 'SQL',                1.30, 'TECHNICAL'),
(7, 'Python',             1.00, 'TECHNICAL'),
(7, 'Data Analysis',      1.20, 'TECHNICAL'),
(7, 'Excel',              0.80, 'TOOL'),
(7, 'Communication',      1.20, 'SOFT_SKILL'),
(7, 'Problem Solving',    1.00, 'SOFT_SKILL'),
(7, 'Presentation',       0.80, 'SOFT_SKILL'),
(7, 'Cloud',              0.60, 'TECHNICAL');

-- Drive 8: Flipkart SDE
INSERT INTO drive_keywords (drive_id, keyword, weight, category) VALUES
(8, 'Java',               1.50, 'TECHNICAL'),
(8, 'Data Structures',    1.50, 'TECHNICAL'),
(8, 'System Design',      1.30, 'TECHNICAL'),
(8, 'SQL',                1.00, 'TECHNICAL'),
(8, 'Spring Boot',        1.00, 'FRAMEWORK'),
(8, 'Microservices',      1.00, 'TECHNICAL'),
(8, 'Docker',             0.80, 'TOOL'),
(8, 'REST API',           0.80, 'TECHNICAL'),
(8, 'Git',                0.50, 'TOOL');

-- Drive 9: Google Cloud Engineer
INSERT INTO drive_keywords (drive_id, keyword, weight, category) VALUES
(9, 'Cloud Computing',    1.50, 'TECHNICAL'),
(9, 'GCP',                1.50, 'TOOL'),
(9, 'AWS',                1.00, 'TOOL'),
(9, 'Docker',             1.20, 'TOOL'),
(9, 'Kubernetes',         1.30, 'TOOL'),
(9, 'Linux',              1.00, 'TECHNICAL'),
(9, 'Python',             0.80, 'TECHNICAL'),
(9, 'Terraform',          0.80, 'TOOL'),
(9, 'CI/CD',              0.80, 'TECHNICAL'),
(9, 'Networking',         0.70, 'TECHNICAL');

-- Drive 10: TCS Ninja
INSERT INTO drive_keywords (drive_id, keyword, weight, category) VALUES
(10, 'Java',              1.00, 'TECHNICAL'),
(10, 'SQL',               1.00, 'TECHNICAL'),
(10, 'Communication',     1.00, 'SOFT_SKILL'),
(10, 'Team Work',         1.00, 'SOFT_SKILL'),
(10, 'HTML',              0.50, 'TECHNICAL');

-- ============================================================================
-- 10. INSERT SAMPLE RESUMES
-- ============================================================================
INSERT INTO resumes (student_id, file_name, file_path, file_type, file_size, extracted_text, version, is_current) VALUES
(1,  'Aarav_Sharma_Resume_v2.pdf',   '/resumes/1/Aarav_Sharma_Resume_v2.pdf',   'PDF', 245000,
     'Aarav Sharma | Java Developer | CSE | Chitkara University\nSkills: Java, Python, React, Spring Boot, SQL, AWS, Docker, Data Structures, REST API, Git\nProjects: E-Commerce Platform built with Spring Boot and React featuring microservices architecture, payment gateway integration. Chat Application using WebSocket for real-time messaging. ML-based Recommendation System using collaborative filtering.\nCertifications: AWS Certified Cloud Practitioner, Oracle Java SE 11\nEducation: B.E. Computer Science Engineering, CGPA: 9.2/10\nExperience: Summer Intern at Infosys (2024) - Developed REST APIs using Spring Boot',
     2, TRUE),
(2,  'Priya_Patel_Resume.pdf',       '/resumes/2/Priya_Patel_Resume.pdf',       'PDF', 198000,
     'Priya Patel | Python Developer & ML Engineer | CSE | Chitkara University\nSkills: Python, Django, JavaScript, Node.js, MongoDB, Machine Learning, TensorFlow, NLP, Data Analysis\nProjects: Sentiment Analysis Tool using NLP and BERT, Student Portal with Django REST Framework, Image Classifier using CNN with 95% accuracy\nCertifications: Google TensorFlow Developer Certificate, Python PCEP\nEducation: B.E. CSE, CGPA: 8.8/10',
     1, TRUE),
(4,  'Ananya_Singh_Resume.pdf',      '/resumes/4/Ananya_Singh_Resume.pdf',      'PDF', 312000,
     'Ananya Singh | Software Engineer | CSE | Chitkara University\nSkills: C++, Python, Data Structures, Algorithms, Machine Learning, SQL, Kubernetes, System Design, Distributed Systems\nProjects: Competitive Programming Online Judge built with C++ backend, Distributed Cache System with consistent hashing, Fraud Detection ML Model with 98% recall\nCertifications: Google Cloud Associate, LeetCode Knight Rating 2100+\nEducation: B.E. CSE, CGPA: 9.5/10\nAchievements: ACM ICPC Regionalist, 5-star on CodeChef, 3x Hackathon Winner',
     1, TRUE),
(6,  'Neha_Kapoor_Resume.pdf',       '/resumes/6/Neha_Kapoor_Resume.pdf',       'PDF', 275000,
     'Neha Kapoor | Full Stack Developer | IT | Chitkara University\nSkills: Java, Spring Boot, React, SQL, MongoDB, Docker, Kubernetes, REST API, Microservices, Git, CI/CD\nProjects: Microservices Architecture Demo with service discovery and API gateway, Online Banking System with transaction management, Task Management App with Kanban board\nCertifications: AWS Solutions Architect Associate, Docker Certified Associate\nEducation: B.E. IT, CGPA: 8.5/10',
     1, TRUE),
(10, 'Simran_Kaur_Resume.pdf',       '/resumes/10/Simran_Kaur_Resume.pdf',      'PDF', 290000,
     'Simran Kaur | Software Developer | CSE | Chitkara University\nSkills: Java, Python, C++, SQL, React, Angular, Node.js, AWS, Machine Learning, Data Structures, Algorithms, Spring Boot\nProjects: AI Resume Parser using NLP, Full-Stack E-Learning Platform with React and Node.js, Real-Time Stock Tracker with WebSocket\nCertifications: AWS Certified Developer Associate, Google Cloud Professional Data Engineer\nEducation: B.E. CSE, CGPA: 8.9/10',
     1, TRUE),
(3,  'Rohan_Gupta_Resume.pdf',       '/resumes/3/Rohan_Gupta_Resume.pdf',       'PDF', 180000,
     'Rohan Gupta | IT Graduate | Chitkara University\nSkills: Java, JavaScript, Angular, SQL, Git, Linux\nProjects: Library Management System (Java), Portfolio Website (Angular), REST API Toolkit\nEducation: B.E. IT, CGPA: 7.5/10',
     1, TRUE),
(5,  'Vikram_Reddy_Resume.pdf',      '/resumes/5/Vikram_Reddy_Resume.pdf',      'PDF', 150000,
     'Vikram Reddy | ECE Graduate | Chitkara University\nSkills: C, Embedded C, MATLAB, Python, IoT, Arduino\nProjects: Smart Home Automation (IoT), Signal Processing Toolkit, Drone Controller\nCertifications: Certified LabVIEW Associate Developer\nEducation: B.E. ECE, CGPA: 7.2/10, Active Backlogs: 1',
     1, TRUE),
(9,  'Rahul_Verma_Resume.pdf',       '/resumes/9/Rahul_Verma_Resume.pdf',       'PDF', 125000,
     'Rahul Verma | Mechanical Engineer | Chitkara University\nSkills: Python, MATLAB, AutoCAD, SolidWorks, SQL\nProjects: CAD Drawing Automation Script, Thermal Analysis Simulation\nEducation: B.E. ME, CGPA: 6.5/10, Active Backlogs: 2',
     1, TRUE);

-- ============================================================================
-- 11. INSERT SAMPLE ATS RESULTS
-- ============================================================================
-- Aarav Sharma applying to Google SDE (high score)
INSERT INTO ats_results (student_id, resume_id, drive_id, overall_score, skills_score, keywords_score, projects_score, education_score, certifications_score, completeness_score, matched_keywords, missing_keywords, detected_skills, is_eligible, borderline_used, eligibility_reasons) VALUES
(1, 1, 1, 85, 22.00, 18.00, 15.00, 12.00, 10.00, 8.00,
 'Java,Python,Data Structures,SQL,Docker,REST API,Git,Cloud Computing',
 'System Design,Distributed Systems,Algorithms,Kubernetes',
 'Java,Python,React,Spring Boot,SQL,AWS,Docker,Data Structures,REST API',
 TRUE, 80, 'CGPA >= 8.0, No backlogs, Branch eligible, ATS score >= 80');

-- Ananya Singh applying to Google SDE (top score)
INSERT INTO ats_results (student_id, resume_id, drive_id, overall_score, skills_score, keywords_score, projects_score, education_score, certifications_score, completeness_score, matched_keywords, missing_keywords, detected_skills, is_eligible, borderline_used, eligibility_reasons) VALUES
(4, 3, 1, 92, 25.00, 22.00, 18.00, 15.00, 7.00, 5.00,
 'C++,Python,Data Structures,Algorithms,SQL,Kubernetes,System Design,Distributed Systems,Problem Solving',
 'Docker,Java',
 'C++,Python,Data Structures,Algorithms,Machine Learning,SQL,Kubernetes',
 TRUE, 80, 'CGPA >= 8.0, No backlogs, Branch eligible, ATS score >= 80');

-- Neha Kapoor applying to Flipkart SDE
INSERT INTO ats_results (student_id, resume_id, drive_id, overall_score, skills_score, keywords_score, projects_score, education_score, certifications_score, completeness_score, matched_keywords, missing_keywords, detected_skills, is_eligible, borderline_used, eligibility_reasons) VALUES
(6, 4, 8, 88, 24.00, 20.00, 16.00, 12.00, 10.00, 6.00,
 'Java,Data Structures,SQL,Spring Boot,Microservices,Docker,REST API,Git',
 'System Design',
 'Java,Spring Boot,React,SQL,MongoDB,Docker,Kubernetes,REST API,Microservices',
 TRUE, 75, 'CGPA >= 7.5, No backlogs, Branch eligible, ATS score >= 75');

-- Simran Kaur applying to Microsoft SDE
INSERT INTO ats_results (student_id, resume_id, drive_id, overall_score, skills_score, keywords_score, projects_score, education_score, certifications_score, completeness_score, matched_keywords, missing_keywords, detected_skills, is_eligible, borderline_used, eligibility_reasons) VALUES
(10, 5, 2, 82, 22.00, 18.00, 14.00, 13.00, 10.00, 5.00,
 'Java,Python,C++,Data Structures,Algorithms,SQL,Cloud Computing',
 'Object-Oriented,Azure,C#',
 'Java,Python,C++,SQL,React,Angular,Node.js,AWS,Machine Learning,Data Structures',
 TRUE, 75, 'CGPA >= 7.5, No backlogs, Branch eligible, ATS score >= 75');

-- Rohan Gupta applying to TCS Digital (borderline)
INSERT INTO ats_results (student_id, resume_id, drive_id, overall_score, skills_score, keywords_score, projects_score, education_score, certifications_score, completeness_score, matched_keywords, missing_keywords, detected_skills, is_eligible, borderline_used, eligibility_reasons) VALUES
(3, 6, 3, 62, 14.00, 12.00, 10.00, 10.00, 5.00, 11.00,
 'Java,SQL,Git,Data Structures',
 'Python,Cloud,Agile,Communication',
 'Java,JavaScript,Angular,SQL,Git,Linux',
 TRUE, 60, 'CGPA >= 6.0, No backlogs, Branch eligible, ATS score >= 60');

-- Vikram Reddy applying to Wipro Elite (low score)
INSERT INTO ats_results (student_id, resume_id, drive_id, overall_score, skills_score, keywords_score, projects_score, education_score, certifications_score, completeness_score, matched_keywords, missing_keywords, detected_skills, is_eligible, borderline_used, eligibility_reasons) VALUES
(5, 7, 6, 48, 8.00, 10.00, 8.00, 10.00, 5.00, 7.00,
 'Python,SQL',
 'Java,HTML,CSS,Communication,Team Work',
 'C,Embedded C,MATLAB,Python,IoT,Arduino',
 FALSE, 55, 'ATS score below minimum threshold of 55');

-- Rahul Verma applying to TCS Ninja (completed drive)
INSERT INTO ats_results (student_id, resume_id, drive_id, overall_score, skills_score, keywords_score, projects_score, education_score, certifications_score, completeness_score, matched_keywords, missing_keywords, detected_skills, is_eligible, borderline_used, eligibility_reasons) VALUES
(9, 8, 10, 55, 10.00, 12.00, 8.00, 8.00, 3.00, 14.00,
 'SQL,Java',
 'Communication,Team Work,HTML',
 'Python,MATLAB,AutoCAD,SolidWorks,SQL',
 TRUE, 50, 'CGPA >= 5.5, Max 2 backlogs allowed, Branch eligible, ATS score >= 50');

-- ============================================================================
-- 12. INSERT SAMPLE ATS SCORE BREAKDOWNS
-- ============================================================================
-- Breakdown for Aarav's Google SDE result (ats_result_id = 1)
INSERT INTO ats_score_breakdown (ats_result_id, category, max_score, achieved_score, details) VALUES
(1, 'Skills Match',       25.00, 22.00, 'Matched 8/12 required skills. Strong Java and Python proficiency.'),
(1, 'Keyword Match',      25.00, 18.00, 'Matched 8/15 keywords. Missing system design and algorithms keywords.'),
(1, 'Projects',           20.00, 15.00, '3 relevant projects found. Good complexity and relevance.'),
(1, 'Education',          15.00, 12.00, 'CGPA 9.2 - Excellent. B.E. CSE from recognized university.'),
(1, 'Certifications',     10.00, 10.00, '2 relevant certifications found (AWS, Oracle Java).'),
(1, 'Completeness',       5.00,  8.00,  'Resume well-structured with all major sections present.');

-- Breakdown for Ananya's Google SDE result (ats_result_id = 2)
INSERT INTO ats_score_breakdown (ats_result_id, category, max_score, achieved_score, details) VALUES
(2, 'Skills Match',       25.00, 25.00, 'Exceptional skills match. C++, Python, DS, Algorithms all present.'),
(2, 'Keyword Match',      25.00, 22.00, 'Matched 9/15 keywords. Strong algorithmic and system design presence.'),
(2, 'Projects',           20.00, 18.00, 'Highly relevant projects with competitive programming background.'),
(2, 'Education',          15.00, 15.00, 'CGPA 9.5 - Outstanding. Top of class.'),
(2, 'Certifications',     10.00, 7.00,  'Google Cloud Associate certification. LeetCode rating notable.'),
(2, 'Completeness',       5.00,  5.00,  'All sections present and well-formatted.');

-- ============================================================================
-- 13. INSERT SAMPLE ATS KEYWORDS TRACKING
-- ============================================================================
-- For Aarav's Google SDE analysis (ats_result_id = 1)
INSERT INTO ats_keywords (ats_result_id, keyword, is_matched, category) VALUES
(1, 'Data Structures',     TRUE,  'TECHNICAL'),
(1, 'Algorithms',          FALSE, 'TECHNICAL'),
(1, 'System Design',       FALSE, 'TECHNICAL'),
(1, 'Distributed Systems', FALSE, 'TECHNICAL'),
(1, 'Java',                TRUE,  'TECHNICAL'),
(1, 'Python',              TRUE,  'TECHNICAL'),
(1, 'SQL',                 TRUE,  'TECHNICAL'),
(1, 'Cloud Computing',     TRUE,  'TECHNICAL'),
(1, 'Kubernetes',          FALSE, 'TOOL'),
(1, 'Docker',              TRUE,  'TOOL'),
(1, 'Problem Solving',     TRUE,  'SOFT_SKILL'),
(1, 'Team Collaboration',  FALSE, 'SOFT_SKILL'),
(1, 'REST API',            TRUE,  'TECHNICAL'),
(1, 'Git',                 TRUE,  'TOOL');

-- ============================================================================
-- 14. INSERT SAMPLE RESUME SUGGESTIONS
-- ============================================================================
INSERT INTO resume_suggestions (ats_result_id, student_id, category, suggestion, priority, is_completed) VALUES
(1, 1, 'SKILLS',          'Add "Algorithms" and "System Design" as explicit keywords in your skills section.',    'HIGH',   FALSE),
(1, 1, 'PROJECTS',        'Mention distributed systems concepts in your project descriptions.',                     'MEDIUM', FALSE),
(1, 1, 'SKILLS',          'Add Kubernetes experience or mention container orchestration.',                          'MEDIUM', FALSE),
(1, 1, 'FORMATTING',      'Consider adding a summary section highlighting your competitive programming experience.','LOW',    FALSE),

(5, 3, 'SKILLS',          'Add Python programming skills with specific frameworks.',                               'HIGH',   FALSE),
(5, 3, 'CERTIFICATIONS',  'Consider obtaining AWS or GCP cloud certification.',                                    'MEDIUM', FALSE),
(5, 3, 'PROJECTS',        'Add a project demonstrating cloud computing or DevOps skills.',                         'HIGH',   FALSE),

(6, 5, 'SKILLS',          'Add Java and web development skills to increase eligibility.',                          'HIGH',   FALSE),
(6, 5, 'PROJECTS',        'Include projects that demonstrate software development capabilities.',                  'HIGH',   FALSE),
(6, 5, 'FORMATTING',      'Restructure resume to highlight transferable skills for IT roles.',                     'MEDIUM', FALSE);

-- ============================================================================
-- 15. INSERT SAMPLE APPLICATIONS (varied statuses)
-- ============================================================================
INSERT INTO applications (student_id, drive_id, ats_result_id, status, applied_at, interview_date, remarks) VALUES
-- Aarav -> Google SDE (shortlisted)
(1, 1, 1, 'SHORTLISTED', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY), 'Strong technical profile. Schedule for coding round.'),

-- Ananya -> Google SDE (interview scheduled)
(4, 1, 2, 'INTERVIEW_SCHEDULED', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY), 'Outstanding profile. Fast-tracked to system design round.'),

-- Neha -> Flipkart SDE (under review)
(6, 8, 3, 'UNDER_REVIEW', DATE_SUB(NOW(), INTERVAL 3 DAY), NULL, 'Full-stack profile under evaluation.'),

-- Simran -> Microsoft SDE (applied)
(10, 2, 4, 'APPLIED', DATE_SUB(NOW(), INTERVAL 1 DAY), NULL, NULL),

-- Rohan -> TCS Digital (applied)
(3, 3, 5, 'APPLIED', DATE_SUB(NOW(), INTERVAL 2 DAY), NULL, NULL),

-- Vikram -> Wipro Elite (rejected due to low ATS)
(5, 6, 6, 'REJECTED', DATE_SUB(NOW(), INTERVAL 7 DAY), NULL, 'ATS score below minimum threshold. Resume improvement needed.'),

-- Rahul -> TCS Ninja (selected - completed drive)
(9, 10, 7, 'SELECTED', DATE_SUB(NOW(), INTERVAL 45 DAY), DATE_SUB(NOW(), INTERVAL 20 DAY), 'Selected after technical interview. Offer letter sent.'),

-- Aarav -> Microsoft SDE (applied to multiple)
(1, 2, NULL, 'APPLIED', DATE_SUB(NOW(), INTERVAL 1 DAY), NULL, NULL),

-- Priya -> TCS Digital
(2, 3, NULL, 'SHORTLISTED', DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_ADD(NOW(), INTERVAL 12 DAY), 'Good ML background. Shortlisted for technical round.'),

-- Ananya -> Microsoft SDE
(4, 2, NULL, 'SHORTLISTED', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 8 DAY), 'Outstanding profile.'),

-- Neha -> Deloitte Analyst
(6, 7, NULL, 'APPLIED', DATE_SUB(NOW(), INTERVAL 2 DAY), NULL, NULL),

-- Simran -> Flipkart SDE
(10, 8, NULL, 'UNDER_REVIEW', DATE_SUB(NOW(), INTERVAL 2 DAY), NULL, 'Strong profile being evaluated.'),

-- Aarav -> Infosys Power Programmer
(1, 4, NULL, 'INTERVIEW_SCHEDULED', DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY), 'Selected for coding + HR round.'),

-- Priya -> Deloitte Analyst
(2, 7, NULL, 'APPLIED', DATE_SUB(NOW(), INTERVAL 1 DAY), NULL, NULL),

-- Rohan -> Wipro Elite
(3, 6, NULL, 'APPLIED', DATE_SUB(NOW(), INTERVAL 3 DAY), NULL, NULL);

-- ============================================================================
-- 16. INSERT SAMPLE NOTIFICATIONS
-- ============================================================================
INSERT INTO notifications (user_id, title, message, type, is_read, related_entity_type, related_entity_id) VALUES
-- Admin notifications
(1, 'System Initialized',            'PlaceWise system has been initialized successfully.',                             'SUCCESS', TRUE,  NULL, NULL),
(1, 'New Drive Created',             'Google - Software Development Engineer drive has been created.',                  'INFO',    TRUE,  'DRIVE', 1),
(1, 'New Drive Created',             'Microsoft - Software Engineer drive has been created.',                           'INFO',    TRUE,  'DRIVE', 2),

-- Student notifications: Aarav (user_id = 3)
(3, 'Application Submitted',         'Your application for Google - SDE has been submitted successfully.',              'SUCCESS',        TRUE,  'APPLICATION', 1),
(3, 'ATS Score Available',           'Your resume has been analyzed for Google - SDE. Score: 85/100.',                  'ATS_RESULT',     FALSE, 'ATS_RESULT', 1),
(3, 'Application Shortlisted',      'Congratulations! Your application for Google - SDE has been shortlisted.',        'APPLICATION_UPDATE', FALSE, 'APPLICATION', 1),
(3, 'Interview Scheduled',          'Your interview for Infosys Power Programmer is scheduled.',                       'APPLICATION_UPDATE', FALSE, 'APPLICATION', 13),
(3, 'New Drive Available',          'Microsoft - Software Engineer drive is now accepting applications.',              'DRIVE_ANNOUNCEMENT', FALSE, 'DRIVE', 2),

-- Student notifications: Ananya (user_id = 6)
(6, 'Application Submitted',        'Your application for Google - SDE has been submitted successfully.',              'SUCCESS',        TRUE,  'APPLICATION', 2),
(6, 'ATS Score Available',          'Your resume has been analyzed for Google - SDE. Score: 92/100. Outstanding!',     'ATS_RESULT',     FALSE, 'ATS_RESULT', 2),
(6, 'Interview Scheduled',          'Your interview for Google - SDE is scheduled. Prepare well!',                     'APPLICATION_UPDATE', FALSE, 'APPLICATION', 2),

-- Student notifications: Vikram (user_id = 7)
(7, 'Application Rejected',         'Your application for Wipro Elite has been rejected. ATS score was below minimum.','APPLICATION_UPDATE', FALSE, 'APPLICATION', 6),
(7, 'Resume Tips Available',        'New resume improvement suggestions are available. Check your ATS results.',       'INFO',           FALSE, 'ATS_RESULT', 6),

-- Student notifications: Rahul (user_id = 11)
(11, 'Placement Confirmed!',        'Congratulations! You have been selected by TCS (Ninja). Package: 3.6 LPA.',      'SUCCESS',        TRUE,  'APPLICATION', 7),

-- Bulk drive announcements (all students)
(3,  'New Drive: Flipkart SDE',     'Flipkart is hiring! SDE role with 18 LPA package. Apply before deadline.',       'DRIVE_ANNOUNCEMENT', FALSE, 'DRIVE', 8),
(4,  'New Drive: Flipkart SDE',     'Flipkart is hiring! SDE role with 18 LPA package. Apply before deadline.',       'DRIVE_ANNOUNCEMENT', FALSE, 'DRIVE', 8),
(5,  'New Drive: Amazon SDE Intern', 'Amazon SDE Intern positions available for 2026 batch.',                          'DRIVE_ANNOUNCEMENT', FALSE, 'DRIVE', 5),
(8,  'New Drive: TCS Digital',      'TCS Digital is hiring! Apply before the deadline.',                               'DRIVE_ANNOUNCEMENT', FALSE, 'DRIVE', 3),
(12, 'New Drive: Wipro Elite',      'Wipro Elite hiring for all branches. Min CGPA: 6.0.',                             'DRIVE_ANNOUNCEMENT', FALSE, 'DRIVE', 6);

-- ============================================================================
-- 17. INSERT ADMIN SETTINGS
-- ============================================================================
INSERT INTO admin_settings (setting_key, setting_value, description, updated_by) VALUES
('ats.borderline',               '70',                          'Default minimum ATS score threshold for eligibility',              1),
('ats.skills_weight',            '25',                          'Weight percentage for skills matching in ATS scoring',             1),
('ats.keywords_weight',          '25',                          'Weight percentage for keyword matching in ATS scoring',            1),
('ats.projects_weight',          '20',                          'Weight percentage for project relevance in ATS scoring',           1),
('ats.education_weight',         '15',                          'Weight percentage for education quality in ATS scoring',           1),
('ats.certifications_weight',    '10',                          'Weight percentage for certifications in ATS scoring',              1),
('ats.completeness_weight',      '5',                           'Weight percentage for resume completeness in ATS scoring',         1),
('system.university_name',       'Chitkara University',         'Default university name for student profiles',                     1),
('system.current_academic_year', '2025-2026',                   'Current academic year',                                           1),
('system.max_resume_size_mb',    '5',                           'Maximum resume file size in megabytes',                           1),
('system.allowed_resume_types',  'PDF,DOCX',                    'Comma-separated list of allowed resume file types',               1),
('notification.email_enabled',   'false',                       'Whether to send email notifications',                             1),
('notification.auto_cleanup_days','90',                         'Number of days after which read notifications are auto-deleted',   1),
('placement.max_applications',   '10',                          'Maximum number of active applications per student',               1),
('placement.allow_multiple_offers', 'false',                    'Whether students can hold multiple placement offers',             1);

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

SELECT 'Sample data inserted successfully!' AS status;
SELECT CONCAT('Users: ', COUNT(*)) AS counts FROM users
UNION ALL SELECT CONCAT('Students: ', COUNT(*)) FROM students
UNION ALL SELECT CONCAT('Companies: ', COUNT(*)) FROM companies
UNION ALL SELECT CONCAT('Drives: ', COUNT(*)) FROM placement_drives
UNION ALL SELECT CONCAT('Skills: ', COUNT(*)) FROM skills
UNION ALL SELECT CONCAT('Applications: ', COUNT(*)) FROM applications
UNION ALL SELECT CONCAT('Notifications: ', COUNT(*)) FROM notifications;
