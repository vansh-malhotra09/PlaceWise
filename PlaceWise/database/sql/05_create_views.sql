-- ============================================================================
-- PlaceWise Database Views Script
-- Smart Student Placement & Eligibility Management System
-- File: 05_create_views.sql
-- Description: Creates database views for common query patterns
-- ============================================================================

USE placewise_db;

-- ============================================================================
-- VIEW 1: view_student_profiles
-- Joins users and students tables with computed fields
-- ============================================================================
DROP VIEW IF EXISTS view_student_profiles;
CREATE VIEW view_student_profiles AS
SELECT
    s.id AS student_id,
    u.id AS user_id,
    u.email,
    u.role,
    u.is_active AS account_active,
    s.full_name,
    s.registration_number,
    s.phone,
    s.university,
    s.branch,
    s.graduation_year,
    s.cgpa,
    s.active_backlogs,
    s.technical_skills,
    s.projects,
    s.certifications,
    s.profile_picture_path,
    s.profile_completion,
    u.last_login,
    u.created_at AS account_created,
    s.updated_at AS profile_updated,
    -- Computed fields
    CASE
        WHEN s.cgpa >= 9.0 THEN 'OUTSTANDING'
        WHEN s.cgpa >= 8.0 THEN 'EXCELLENT'
        WHEN s.cgpa >= 7.0 THEN 'GOOD'
        WHEN s.cgpa >= 6.0 THEN 'AVERAGE'
        ELSE 'BELOW_AVERAGE'
    END AS academic_grade,
    CASE
        WHEN s.active_backlogs = 0 THEN 'CLEAR'
        ELSE CONCAT(s.active_backlogs, ' BACKLOG(S)')
    END AS backlog_status,
    CASE
        WHEN s.profile_completion >= 90 THEN 'COMPLETE'
        WHEN s.profile_completion >= 70 THEN 'GOOD'
        WHEN s.profile_completion >= 50 THEN 'PARTIAL'
        ELSE 'INCOMPLETE'
    END AS profile_status,
    (SELECT COUNT(*) FROM applications a WHERE a.student_id = s.id) AS total_applications,
    (SELECT COUNT(*) FROM applications a WHERE a.student_id = s.id AND a.status = 'SELECTED') AS total_selections,
    (SELECT COUNT(*) FROM resumes r WHERE r.student_id = s.id AND r.is_current = TRUE) AS has_current_resume
FROM students s
JOIN users u ON s.user_id = u.id;

-- ============================================================================
-- VIEW 2: view_active_placement_drives
-- Active placement drives with company information
-- ============================================================================
DROP VIEW IF EXISTS view_active_placement_drives;
CREATE VIEW view_active_placement_drives AS
SELECT
    pd.id AS drive_id,
    c.id AS company_id,
    c.name AS company_name,
    c.industry AS company_industry,
    c.logo_path AS company_logo,
    c.website AS company_website,
    pd.job_role,
    pd.job_description,
    pd.package_lpa,
    pd.job_location,
    pd.min_cgpa,
    pd.max_backlogs,
    pd.eligible_branches,
    pd.graduation_year,
    pd.ats_min_score,
    pd.application_deadline,
    pd.max_positions,
    pd.drive_date,
    pd.status,
    pd.created_at,
    -- Computed fields
    CASE
        WHEN pd.application_deadline < NOW() THEN 'EXPIRED'
        WHEN DATEDIFF(pd.application_deadline, NOW()) <= 3 THEN 'CLOSING_SOON'
        WHEN DATEDIFF(pd.application_deadline, NOW()) <= 7 THEN 'OPEN'
        ELSE 'OPEN'
    END AS deadline_status,
    DATEDIFF(pd.application_deadline, NOW()) AS days_remaining,
    (SELECT COUNT(*) FROM applications a WHERE a.drive_id = pd.id) AS total_applications,
    (SELECT COUNT(*) FROM applications a WHERE a.drive_id = pd.id AND a.status = 'SELECTED') AS total_selected,
    (SELECT COUNT(*) FROM applications a WHERE a.drive_id = pd.id AND a.status = 'SHORTLISTED') AS total_shortlisted,
    (SELECT GROUP_CONCAT(sk.name SEPARATOR ', ')
     FROM drive_skills ds JOIN skills sk ON ds.skill_id = sk.id
     WHERE ds.drive_id = pd.id AND ds.is_mandatory = TRUE) AS required_skills,
    (SELECT GROUP_CONCAT(sk.name SEPARATOR ', ')
     FROM drive_skills ds JOIN skills sk ON ds.skill_id = sk.id
     WHERE ds.drive_id = pd.id AND ds.is_mandatory = FALSE) AS preferred_skills
FROM placement_drives pd
JOIN companies c ON pd.company_id = c.id
WHERE pd.is_active = TRUE AND c.is_active = TRUE;

-- ============================================================================
-- VIEW 3: view_student_applications
-- Complete view of student applications with all related data
-- ============================================================================
DROP VIEW IF EXISTS view_student_applications;
CREATE VIEW view_student_applications AS
SELECT
    a.id AS application_id,
    -- Student info
    s.id AS student_id,
    s.full_name AS student_name,
    s.registration_number,
    s.branch AS student_branch,
    s.cgpa AS student_cgpa,
    s.graduation_year AS student_grad_year,
    u.email AS student_email,
    -- Drive info
    pd.id AS drive_id,
    pd.job_role,
    pd.package_lpa,
    pd.job_location,
    pd.min_cgpa AS drive_min_cgpa,
    pd.max_backlogs AS drive_max_backlogs,
    pd.ats_min_score AS drive_min_ats,
    pd.status AS drive_status,
    -- Company info
    c.id AS company_id,
    c.name AS company_name,
    c.industry AS company_industry,
    c.logo_path AS company_logo,
    -- Application info
    a.status AS application_status,
    a.applied_at,
    a.interview_date,
    a.remarks,
    a.updated_at AS application_updated,
    -- ATS info
    a.ats_result_id,
    ar.overall_score AS ats_score,
    ar.is_eligible AS ats_eligible,
    -- Computed fields
    CASE
        WHEN a.status = 'SELECTED' THEN 'PLACED'
        WHEN a.status = 'REJECTED' THEN 'NOT_PLACED'
        ELSE 'IN_PROGRESS'
    END AS placement_status,
    DATEDIFF(NOW(), a.applied_at) AS days_since_applied
FROM applications a
JOIN students s ON a.student_id = s.id
JOIN users u ON s.user_id = u.id
JOIN placement_drives pd ON a.drive_id = pd.id
JOIN companies c ON pd.company_id = c.id
LEFT JOIN ats_results ar ON a.ats_result_id = ar.id;

-- ============================================================================
-- VIEW 4: view_placement_statistics
-- Aggregate statistics for the admin dashboard
-- ============================================================================
DROP VIEW IF EXISTS view_placement_statistics;
CREATE VIEW view_placement_statistics AS
SELECT
    -- Student statistics
    (SELECT COUNT(*) FROM students) AS total_students,
    (SELECT COUNT(DISTINCT s.id)
     FROM students s
     JOIN applications a ON s.id = a.student_id
     WHERE a.status = 'SELECTED') AS total_placed_students,
    (SELECT ROUND(
        (SELECT COUNT(DISTINCT s.id)
         FROM students s
         JOIN applications a ON s.id = a.student_id
         WHERE a.status = 'SELECTED') * 100.0 /
        NULLIF((SELECT COUNT(*) FROM students), 0), 2
    )) AS placement_percentage,

    -- Package statistics
    (SELECT ROUND(AVG(pd.package_lpa), 2)
     FROM applications a
     JOIN placement_drives pd ON a.drive_id = pd.id
     WHERE a.status = 'SELECTED') AS avg_package_lpa,
    (SELECT MAX(pd.package_lpa)
     FROM applications a
     JOIN placement_drives pd ON a.drive_id = pd.id
     WHERE a.status = 'SELECTED') AS highest_package_lpa,
    (SELECT MIN(pd.package_lpa)
     FROM applications a
     JOIN placement_drives pd ON a.drive_id = pd.id
     WHERE a.status = 'SELECTED') AS lowest_package_lpa,

    -- Drive statistics
    (SELECT COUNT(*) FROM placement_drives) AS total_drives,
    (SELECT COUNT(*) FROM placement_drives WHERE status = 'UPCOMING' AND is_active = TRUE) AS upcoming_drives,
    (SELECT COUNT(*) FROM placement_drives WHERE status = 'ONGOING' AND is_active = TRUE) AS ongoing_drives,
    (SELECT COUNT(*) FROM placement_drives WHERE status = 'COMPLETED') AS completed_drives,

    -- Application statistics
    (SELECT COUNT(*) FROM applications) AS total_applications,
    (SELECT COUNT(*) FROM applications WHERE status = 'APPLIED') AS pending_applications,
    (SELECT COUNT(*) FROM applications WHERE status = 'SHORTLISTED') AS shortlisted_applications,
    (SELECT COUNT(*) FROM applications WHERE status = 'INTERVIEW_SCHEDULED') AS interview_scheduled,
    (SELECT COUNT(*) FROM applications WHERE status = 'SELECTED') AS selected_applications,
    (SELECT COUNT(*) FROM applications WHERE status = 'REJECTED') AS rejected_applications,

    -- Company statistics
    (SELECT COUNT(*) FROM companies WHERE is_active = TRUE) AS active_companies,
    (SELECT COUNT(DISTINCT c.id)
     FROM companies c
     JOIN placement_drives pd ON c.id = pd.company_id
     WHERE pd.status IN ('UPCOMING', 'ONGOING')) AS companies_hiring,

    -- ATS statistics
    (SELECT ROUND(AVG(overall_score), 2) FROM ats_results) AS avg_ats_score,
    (SELECT MAX(overall_score) FROM ats_results) AS highest_ats_score,
    (SELECT COUNT(*) FROM ats_results WHERE is_eligible = TRUE) AS ats_eligible_count,
    (SELECT COUNT(*) FROM ats_results WHERE is_eligible = FALSE) AS ats_ineligible_count;

-- ============================================================================
-- VIEW 5: view_ats_results
-- ATS results with student and drive information
-- ============================================================================
DROP VIEW IF EXISTS view_ats_results;
CREATE VIEW view_ats_results AS
SELECT
    ar.id AS ats_result_id,
    -- Student info
    s.id AS student_id,
    s.full_name AS student_name,
    s.registration_number,
    s.branch AS student_branch,
    s.cgpa AS student_cgpa,
    u.email AS student_email,
    -- Resume info
    r.id AS resume_id,
    r.file_name AS resume_file,
    r.version AS resume_version,
    -- Drive info
    pd.id AS drive_id,
    pd.job_role,
    c.name AS company_name,
    pd.package_lpa,
    pd.ats_min_score AS drive_min_score,
    -- Score details
    ar.overall_score,
    ar.skills_score,
    ar.keywords_score,
    ar.projects_score,
    ar.education_score,
    ar.certifications_score,
    ar.completeness_score,
    ar.matched_keywords,
    ar.missing_keywords,
    ar.detected_skills,
    ar.is_eligible,
    ar.borderline_used,
    ar.eligibility_reasons,
    ar.analyzed_at,
    -- Computed fields
    CASE
        WHEN ar.overall_score >= 90 THEN 'EXCELLENT'
        WHEN ar.overall_score >= 80 THEN 'GOOD'
        WHEN ar.overall_score >= 70 THEN 'AVERAGE'
        WHEN ar.overall_score >= 60 THEN 'BELOW_AVERAGE'
        ELSE 'POOR'
    END AS score_grade,
    (ar.overall_score - pd.ats_min_score) AS score_margin,
    (SELECT COUNT(*) FROM resume_suggestions rs
     WHERE rs.ats_result_id = ar.id AND rs.is_completed = FALSE) AS pending_suggestions
FROM ats_results ar
JOIN students s ON ar.student_id = s.id
JOIN users u ON s.user_id = u.id
JOIN resumes r ON ar.resume_id = r.id
JOIN placement_drives pd ON ar.drive_id = pd.id
JOIN companies c ON pd.company_id = c.id;

SELECT 'All views created successfully!' AS status;
