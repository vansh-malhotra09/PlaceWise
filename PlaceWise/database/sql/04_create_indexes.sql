-- ============================================================================
-- PlaceWise Additional Indexes Script
-- Smart Student Placement & Eligibility Management System
-- File: 04_create_indexes.sql
-- Description: Creates additional composite and covering indexes for query optimization
-- Note: Basic indexes are already defined in 02_create_tables.sql
-- ============================================================================

USE placewise_db;

-- ============================================================================
-- COMPOSITE INDEXES FOR COMMON QUERY PATTERNS
-- ============================================================================

-- ATS results: Frequently queried by student + drive combination
CREATE INDEX idx_ats_student_drive 
    ON ats_results(student_id, drive_id);

-- Applications: Student's applications filtered by status
CREATE INDEX idx_apps_student_status 
    ON applications(student_id, status);

-- Placement drives: Active drives sorted by deadline (dashboard query)
CREATE INDEX idx_drives_active_deadline 
    ON placement_drives(is_active, application_deadline);

-- Resumes: Finding current resume for a student
CREATE INDEX idx_resumes_student_current 
    ON resumes(student_id, is_current);

-- Notifications: Unread notifications for a user sorted by date
CREATE INDEX idx_notifications_user_read 
    ON notifications(user_id, is_read, created_at);

-- ============================================================================
-- ADDITIONAL PERFORMANCE INDEXES
-- ============================================================================

-- Students: Eligibility check (branch + CGPA + backlogs + graduation year)
CREATE INDEX idx_students_eligibility 
    ON students(branch, cgpa, active_backlogs, graduation_year);

-- Placement drives: Filter by graduation year and status
CREATE INDEX idx_drives_grad_status 
    ON placement_drives(graduation_year, status, is_active);

-- Applications: Drive-level application listing with status
CREATE INDEX idx_apps_drive_status 
    ON applications(drive_id, status);

-- ATS results: Score-based filtering for eligibility
CREATE INDEX idx_ats_score_eligible 
    ON ats_results(overall_score, is_eligible);

-- Drive keywords: Lookup by drive + category
CREATE INDEX idx_drive_keywords_category 
    ON drive_keywords(drive_id, category);

-- Resume suggestions: Finding pending suggestions for a student
CREATE INDEX idx_suggestions_pending 
    ON resume_suggestions(student_id, is_completed, priority);

-- Student skills: Lookup by skill (find all students with a skill)
CREATE INDEX idx_student_skills_skill 
    ON student_skills(skill_id, proficiency_level);

-- Companies: Active companies lookup
CREATE INDEX idx_companies_active 
    ON companies(is_active, name);

-- ATS keywords: Matched keywords lookup
CREATE INDEX idx_ats_keywords_matched 
    ON ats_keywords(ats_result_id, is_matched);

SELECT 'All additional indexes created successfully!' AS status;
