-- ============================================================================
-- PlaceWise Table Creation Script
-- Smart Student Placement & Eligibility Management System
-- File: 02_create_tables.sql
-- Description: Creates all tables with proper relationships, indexes, and constraints
-- ============================================================================

USE placewise_db;

-- Disable foreign key checks during table creation for clean re-runs
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================================
-- 1. USERS TABLE - Authentication and role management
-- ============================================================================
DROP TABLE IF EXISTS users;
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login DATETIME,
    INDEX idx_users_email (email),
    INDEX idx_users_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 2. STUDENTS TABLE - Student profile information
-- ============================================================================
DROP TABLE IF EXISTS students;
CREATE TABLE students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    full_name VARCHAR(255) NOT NULL,
    registration_number VARCHAR(50) UNIQUE,
    phone VARCHAR(20),
    university VARCHAR(255) DEFAULT 'Chitkara University',
    branch VARCHAR(100),
    graduation_year INT,
    cgpa DECIMAL(3,2),
    active_backlogs INT DEFAULT 0,
    technical_skills TEXT,
    projects TEXT,
    certifications TEXT,
    profile_picture_path VARCHAR(500),
    profile_completion INT DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_students_branch (branch),
    INDEX idx_students_cgpa (cgpa),
    INDEX idx_students_grad_year (graduation_year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 3. COMPANIES TABLE - Company information for placement drives
-- ============================================================================
DROP TABLE IF EXISTS companies;
CREATE TABLE companies (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    industry VARCHAR(100),
    website VARCHAR(500),
    logo_path VARCHAR(500),
    description TEXT,
    headquarters VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_companies_name (name),
    INDEX idx_companies_industry (industry)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 4. PLACEMENT_DRIVES TABLE - Placement drive details and eligibility criteria
-- ============================================================================
DROP TABLE IF EXISTS placement_drives;
CREATE TABLE placement_drives (
    id INT AUTO_INCREMENT PRIMARY KEY,
    company_id INT NOT NULL,
    job_role VARCHAR(255) NOT NULL,
    job_description TEXT,
    package_lpa DECIMAL(5,2),
    job_location VARCHAR(255),
    min_cgpa DECIMAL(3,2) DEFAULT 0.00,
    max_backlogs INT DEFAULT 0,
    eligible_branches TEXT,
    graduation_year INT,
    ats_min_score INT DEFAULT 70,
    application_deadline DATETIME,
    max_positions INT DEFAULT 0,
    drive_date DATETIME,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    status ENUM('UPCOMING', 'ONGOING', 'COMPLETED', 'CANCELLED') DEFAULT 'UPCOMING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    INDEX idx_drives_company (company_id),
    INDEX idx_drives_status (status),
    INDEX idx_drives_deadline (application_deadline)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 5. SKILLS TABLE - Master list of technical and soft skills
-- ============================================================================
DROP TABLE IF EXISTS skills;
CREATE TABLE skills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(50),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 6. STUDENT_SKILLS TABLE - Many-to-many: students <-> skills
-- ============================================================================
DROP TABLE IF EXISTS student_skills;
CREATE TABLE student_skills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    skill_id INT NOT NULL,
    proficiency_level ENUM('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT') DEFAULT 'INTERMEDIATE',
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE,
    UNIQUE KEY uk_student_skill (student_id, skill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 7. DRIVE_SKILLS TABLE - Required skills per placement drive
-- ============================================================================
DROP TABLE IF EXISTS drive_skills;
CREATE TABLE drive_skills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    drive_id INT NOT NULL,
    skill_id INT NOT NULL,
    is_mandatory BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (drive_id) REFERENCES placement_drives(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE,
    UNIQUE KEY uk_drive_skill (drive_id, skill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 8. DRIVE_KEYWORDS TABLE - ATS keywords per placement drive
-- ============================================================================
DROP TABLE IF EXISTS drive_keywords;
CREATE TABLE drive_keywords (
    id INT AUTO_INCREMENT PRIMARY KEY,
    drive_id INT NOT NULL,
    keyword VARCHAR(255) NOT NULL,
    weight DECIMAL(3,2) DEFAULT 1.00,
    category ENUM('TECHNICAL', 'SOFT_SKILL', 'TOOL', 'FRAMEWORK', 'CERTIFICATION', 'OTHER') DEFAULT 'TECHNICAL',
    FOREIGN KEY (drive_id) REFERENCES placement_drives(id) ON DELETE CASCADE,
    INDEX idx_drive_keywords (drive_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 9. RESUMES TABLE - Student resume uploads and extracted text
-- ============================================================================
DROP TABLE IF EXISTS resumes;
CREATE TABLE resumes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_type ENUM('PDF', 'DOCX') NOT NULL,
    file_size BIGINT,
    extracted_text LONGTEXT,
    version INT DEFAULT 1,
    is_current BOOLEAN DEFAULT TRUE,
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    INDEX idx_resumes_student (student_id),
    INDEX idx_resumes_current (is_current)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 10. ATS_RESULTS TABLE - ATS analysis results per student/drive
-- ============================================================================
DROP TABLE IF EXISTS ats_results;
CREATE TABLE ats_results (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    resume_id INT NOT NULL,
    drive_id INT NOT NULL,
    overall_score INT NOT NULL DEFAULT 0,
    skills_score DECIMAL(5,2) DEFAULT 0,
    keywords_score DECIMAL(5,2) DEFAULT 0,
    projects_score DECIMAL(5,2) DEFAULT 0,
    education_score DECIMAL(5,2) DEFAULT 0,
    certifications_score DECIMAL(5,2) DEFAULT 0,
    completeness_score DECIMAL(5,2) DEFAULT 0,
    matched_keywords TEXT,
    missing_keywords TEXT,
    detected_skills TEXT,
    is_eligible BOOLEAN DEFAULT FALSE,
    borderline_used INT DEFAULT 70,
    eligibility_reasons TEXT,
    analyzed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (resume_id) REFERENCES resumes(id) ON DELETE CASCADE,
    FOREIGN KEY (drive_id) REFERENCES placement_drives(id) ON DELETE CASCADE,
    INDEX idx_ats_student (student_id),
    INDEX idx_ats_drive (drive_id),
    INDEX idx_ats_score (overall_score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 11. ATS_KEYWORDS TABLE - Detailed keyword matching per ATS analysis
-- ============================================================================
DROP TABLE IF EXISTS ats_keywords;
CREATE TABLE ats_keywords (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ats_result_id INT NOT NULL,
    keyword VARCHAR(255) NOT NULL,
    is_matched BOOLEAN DEFAULT FALSE,
    category VARCHAR(50),
    FOREIGN KEY (ats_result_id) REFERENCES ats_results(id) ON DELETE CASCADE,
    INDEX idx_ats_keywords_result (ats_result_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 12. ATS_SCORE_BREAKDOWN TABLE - Detailed score breakdown per category
-- ============================================================================
DROP TABLE IF EXISTS ats_score_breakdown;
CREATE TABLE ats_score_breakdown (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ats_result_id INT NOT NULL,
    category VARCHAR(50) NOT NULL,
    max_score DECIMAL(5,2) NOT NULL,
    achieved_score DECIMAL(5,2) NOT NULL,
    details TEXT,
    FOREIGN KEY (ats_result_id) REFERENCES ats_results(id) ON DELETE CASCADE,
    INDEX idx_breakdown_result (ats_result_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 13. RESUME_SUGGESTIONS TABLE - AI-generated resume improvement suggestions
-- ============================================================================
DROP TABLE IF EXISTS resume_suggestions;
CREATE TABLE resume_suggestions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ats_result_id INT NOT NULL,
    student_id INT NOT NULL,
    category ENUM('SKILLS', 'PROJECTS', 'EDUCATION', 'CERTIFICATIONS', 'FORMATTING') NOT NULL,
    suggestion TEXT NOT NULL,
    priority ENUM('HIGH', 'MEDIUM', 'LOW') DEFAULT 'MEDIUM',
    is_completed BOOLEAN DEFAULT FALSE,
    completed_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ats_result_id) REFERENCES ats_results(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    INDEX idx_suggestions_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 14. APPLICATIONS TABLE - Student applications to placement drives
-- ============================================================================
DROP TABLE IF EXISTS applications;
CREATE TABLE applications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    drive_id INT NOT NULL,
    ats_result_id INT,
    status ENUM('APPLIED', 'UNDER_REVIEW', 'SHORTLISTED', 'INTERVIEW_SCHEDULED', 'SELECTED', 'REJECTED') DEFAULT 'APPLIED',
    applied_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    interview_date DATETIME,
    remarks TEXT,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (drive_id) REFERENCES placement_drives(id) ON DELETE CASCADE,
    FOREIGN KEY (ats_result_id) REFERENCES ats_results(id) ON DELETE SET NULL,
    UNIQUE KEY uk_student_drive (student_id, drive_id),
    INDEX idx_applications_status (status),
    INDEX idx_applications_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 15. NOTIFICATIONS TABLE - System notifications for users
-- ============================================================================
DROP TABLE IF EXISTS notifications;
CREATE TABLE notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    type ENUM('INFO', 'SUCCESS', 'WARNING', 'ERROR', 'APPLICATION_UPDATE', 'DRIVE_ANNOUNCEMENT', 'ATS_RESULT') DEFAULT 'INFO',
    is_read BOOLEAN DEFAULT FALSE,
    related_entity_type VARCHAR(50),
    related_entity_id INT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_notifications_user (user_id),
    INDEX idx_notifications_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 16. ADMIN_SETTINGS TABLE - Configurable system settings
-- ============================================================================
DROP TABLE IF EXISTS admin_settings;
CREATE TABLE admin_settings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(100) NOT NULL UNIQUE,
    setting_value TEXT NOT NULL,
    description VARCHAR(500),
    updated_by INT,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

SELECT 'All 16 tables created successfully!' AS status;
