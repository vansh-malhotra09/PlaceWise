-- ============================================================================
-- PlaceWise Database Reset Script
-- Smart Student Placement & Eligibility Management System
-- File: 07_reset_database.sql
-- Description: Complete database reset - drops and recreates everything
-- WARNING: This will DELETE ALL DATA. Use with extreme caution!
-- ============================================================================

-- ============================================================================
-- SAFETY CHECK - Uncomment the line below to enable reset
-- ============================================================================
-- SET @CONFIRM_RESET = TRUE;

SELECT '========================================' AS '';
SELECT 'PlaceWise Database Reset Script' AS '';
SELECT 'WARNING: This will DELETE ALL DATA!' AS '';
SELECT '========================================' AS '';

-- ============================================================================
-- STEP 1: Drop the entire database
-- ============================================================================
DROP DATABASE IF EXISTS placewise_db;
SELECT 'Step 1: Database dropped.' AS status;

-- ============================================================================
-- STEP 2: Recreate the database
-- ============================================================================
CREATE DATABASE placewise_db 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;
SELECT 'Step 2: Database recreated.' AS status;

USE placewise_db;

-- ============================================================================
-- STEP 3: Source the table creation script
-- Run this manually or use the following commands:
--   mysql -u root -p < 01_create_database.sql
--   mysql -u root -p < 02_create_tables.sql
--   mysql -u root -p < 03_insert_sample_data.sql
--   mysql -u root -p < 04_create_indexes.sql
--   mysql -u root -p < 05_create_views.sql
--   mysql -u root -p < 06_create_procedures.sql
--
-- Or use SOURCE commands (when running from mysql client):
--   SOURCE 01_create_database.sql;
--   SOURCE 02_create_tables.sql;
--   SOURCE 03_insert_sample_data.sql;
--   SOURCE 04_create_indexes.sql;
--   SOURCE 05_create_views.sql;
--   SOURCE 06_create_procedures.sql;
-- ============================================================================

-- For inline execution, we recreate all tables here:

SET FOREIGN_KEY_CHECKS = 0;

-- Drop all tables in dependency order
DROP TABLE IF EXISTS admin_settings;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS applications;
DROP TABLE IF EXISTS resume_suggestions;
DROP TABLE IF EXISTS ats_score_breakdown;
DROP TABLE IF EXISTS ats_keywords;
DROP TABLE IF EXISTS ats_results;
DROP TABLE IF EXISTS resumes;
DROP TABLE IF EXISTS drive_keywords;
DROP TABLE IF EXISTS drive_skills;
DROP TABLE IF EXISTS student_skills;
DROP TABLE IF EXISTS skills;
DROP TABLE IF EXISTS placement_drives;
DROP TABLE IF EXISTS companies;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS users;

-- Drop all views
DROP VIEW IF EXISTS view_student_profiles;
DROP VIEW IF EXISTS view_active_placement_drives;
DROP VIEW IF EXISTS view_student_applications;
DROP VIEW IF EXISTS view_placement_statistics;
DROP VIEW IF EXISTS view_ats_results;

-- Drop all procedures
DROP PROCEDURE IF EXISTS sp_update_application_status;
DROP PROCEDURE IF EXISTS sp_get_placement_statistics;
DROP PROCEDURE IF EXISTS sp_get_eligible_drives;

SET FOREIGN_KEY_CHECKS = 1;

SELECT 'Step 3: All objects dropped successfully.' AS status;

-- ============================================================================
-- STEP 4: Recreate tables
-- ============================================================================

-- 1. users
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

-- 2. students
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

-- 3. companies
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

-- 4. placement_drives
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

-- 5. skills
CREATE TABLE skills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(50),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. student_skills
CREATE TABLE student_skills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    skill_id INT NOT NULL,
    proficiency_level ENUM('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT') DEFAULT 'INTERMEDIATE',
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE,
    UNIQUE KEY uk_student_skill (student_id, skill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. drive_skills
CREATE TABLE drive_skills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    drive_id INT NOT NULL,
    skill_id INT NOT NULL,
    is_mandatory BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (drive_id) REFERENCES placement_drives(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE,
    UNIQUE KEY uk_drive_skill (drive_id, skill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. drive_keywords
CREATE TABLE drive_keywords (
    id INT AUTO_INCREMENT PRIMARY KEY,
    drive_id INT NOT NULL,
    keyword VARCHAR(255) NOT NULL,
    weight DECIMAL(3,2) DEFAULT 1.00,
    category ENUM('TECHNICAL', 'SOFT_SKILL', 'TOOL', 'FRAMEWORK', 'CERTIFICATION', 'OTHER') DEFAULT 'TECHNICAL',
    FOREIGN KEY (drive_id) REFERENCES placement_drives(id) ON DELETE CASCADE,
    INDEX idx_drive_keywords (drive_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. resumes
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

-- 10. ats_results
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

-- 11. ats_keywords
CREATE TABLE ats_keywords (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ats_result_id INT NOT NULL,
    keyword VARCHAR(255) NOT NULL,
    is_matched BOOLEAN DEFAULT FALSE,
    category VARCHAR(50),
    FOREIGN KEY (ats_result_id) REFERENCES ats_results(id) ON DELETE CASCADE,
    INDEX idx_ats_keywords_result (ats_result_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. ats_score_breakdown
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

-- 13. resume_suggestions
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

-- 14. applications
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

-- 15. notifications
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

-- 16. admin_settings
CREATE TABLE admin_settings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(100) NOT NULL UNIQUE,
    setting_value TEXT NOT NULL,
    description VARCHAR(500),
    updated_by INT,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SELECT 'Step 4: All tables recreated.' AS status;

-- ============================================================================
-- STEP 5: Reminder to run remaining scripts
-- ============================================================================
SELECT '========================================' AS '';
SELECT 'Database reset complete!' AS '';
SELECT 'Next steps:' AS '';
SELECT '  1. Run 03_insert_sample_data.sql' AS '';
SELECT '  2. Run 04_create_indexes.sql' AS '';
SELECT '  3. Run 05_create_views.sql' AS '';
SELECT '  4. Run 06_create_procedures.sql' AS '';
SELECT '  5. Run 08_verify_database.sql' AS '';
SELECT '========================================' AS '';
