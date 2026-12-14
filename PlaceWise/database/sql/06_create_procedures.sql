-- ============================================================================
-- PlaceWise Stored Procedures Script
-- Smart Student Placement & Eligibility Management System
-- File: 06_create_procedures.sql
-- Description: Creates stored procedures for business logic operations
-- ============================================================================

USE placewise_db;

-- ============================================================================
-- PROCEDURE 1: sp_update_application_status
-- Updates application status. Creates a notification for the student.
-- Parameters:
--   p_app_id     - Application ID to update
--   p_new_status - New status value
--   p_remarks    - Optional remarks/notes
-- ============================================================================
DROP PROCEDURE IF EXISTS sp_update_application_status;

DELIMITER //

CREATE PROCEDURE sp_update_application_status(
    IN p_app_id INT,
    IN p_new_status VARCHAR(30),
    IN p_remarks TEXT
)
BEGIN
    DECLARE v_student_id INT;
    DECLARE v_user_id INT;
    DECLARE v_drive_id INT;
    DECLARE v_company_name VARCHAR(255);
    DECLARE v_job_role VARCHAR(255);
    DECLARE v_old_status VARCHAR(30);
    DECLARE v_notif_title VARCHAR(255);
    DECLARE v_notif_message TEXT;
    DECLARE v_notif_type VARCHAR(30);
    DECLARE v_interview_date DATETIME DEFAULT NULL;

    -- Error handling
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Error updating application status. Transaction rolled back.';
    END;

    -- Validate application exists
    SELECT a.student_id, a.drive_id, a.status,
           s.user_id, c.name, pd.job_role
    INTO v_student_id, v_drive_id, v_old_status,
         v_user_id, v_company_name, v_job_role
    FROM applications a
    JOIN students s ON a.student_id = s.id
    JOIN placement_drives pd ON a.drive_id = pd.id
    JOIN companies c ON pd.company_id = c.id
    WHERE a.id = p_app_id;

    IF v_student_id IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Application not found.';
    END IF;

    -- Validate status transition
    IF v_old_status = p_new_status THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Application is already in the specified status.';
    END IF;

    START TRANSACTION;

    -- If scheduling interview, set interview date to 7 days from now
    IF p_new_status = 'INTERVIEW_SCHEDULED' THEN
        SET v_interview_date = DATE_ADD(NOW(), INTERVAL 7 DAY);
    END IF;

    -- Update the application
    UPDATE applications
    SET status = p_new_status,
        remarks = COALESCE(p_remarks, remarks),
        interview_date = COALESCE(v_interview_date, interview_date),
        updated_at = NOW()
    WHERE id = p_app_id;

    -- Build notification based on new status
    CASE p_new_status
        WHEN 'UNDER_REVIEW' THEN
            SET v_notif_title = CONCAT('Application Under Review - ', v_company_name);
            SET v_notif_message = CONCAT('Your application for ', v_job_role, ' at ', v_company_name, ' is now under review.');
            SET v_notif_type = 'APPLICATION_UPDATE';

        WHEN 'SHORTLISTED' THEN
            SET v_notif_title = CONCAT('Shortlisted! - ', v_company_name);
            SET v_notif_message = CONCAT('Congratulations! You have been shortlisted for ', v_job_role, ' at ', v_company_name, '. Stay prepared for the next round.');
            SET v_notif_type = 'APPLICATION_UPDATE';

        WHEN 'INTERVIEW_SCHEDULED' THEN
            SET v_notif_title = CONCAT('Interview Scheduled - ', v_company_name);
            SET v_notif_message = CONCAT('Your interview for ', v_job_role, ' at ', v_company_name, ' has been scheduled. Check your application for details.');
            SET v_notif_type = 'APPLICATION_UPDATE';

        WHEN 'SELECTED' THEN
            SET v_notif_title = CONCAT('🎉 Placement Confirmed! - ', v_company_name);
            SET v_notif_message = CONCAT('Congratulations! You have been selected for ', v_job_role, ' at ', v_company_name, '! Your placement is confirmed.');
            SET v_notif_type = 'SUCCESS';

        WHEN 'REJECTED' THEN
            SET v_notif_title = CONCAT('Application Update - ', v_company_name);
            SET v_notif_message = CONCAT('We regret to inform you that your application for ', v_job_role, ' at ', v_company_name, ' was not successful. Keep applying to other opportunities!');
            SET v_notif_type = 'APPLICATION_UPDATE';

        ELSE
            SET v_notif_title = CONCAT('Application Update - ', v_company_name);
            SET v_notif_message = CONCAT('Your application for ', v_job_role, ' at ', v_company_name, ' has been updated to: ', p_new_status);
            SET v_notif_type = 'INFO';
    END CASE;

    -- Add remarks to notification if provided
    IF p_remarks IS NOT NULL AND p_remarks != '' THEN
        SET v_notif_message = CONCAT(v_notif_message, '\n\nRemarks: ', p_remarks);
    END IF;

    -- Create notification
    INSERT INTO notifications (user_id, title, message, type, is_read, related_entity_type, related_entity_id, created_at)
    VALUES (v_user_id, v_notif_title, v_notif_message, v_notif_type, FALSE, 'APPLICATION', p_app_id, NOW());

    COMMIT;

    -- Return success message
    SELECT CONCAT('Application #', p_app_id, ' status updated from ', v_old_status, ' to ', p_new_status) AS result,
           v_student_id AS student_id,
           v_company_name AS company,
           v_job_role AS role;
END //

DELIMITER ;

-- ============================================================================
-- PROCEDURE 2: sp_get_placement_statistics
-- Returns comprehensive dashboard statistics
-- ============================================================================
DROP PROCEDURE IF EXISTS sp_get_placement_statistics;

DELIMITER //

CREATE PROCEDURE sp_get_placement_statistics()
BEGIN
    -- Result Set 1: Overall Summary
    SELECT
        (SELECT COUNT(*) FROM students) AS total_students,
        (SELECT COUNT(DISTINCT a.student_id) FROM applications a WHERE a.status = 'SELECTED') AS placed_students,
        (SELECT COUNT(*) FROM students) -
            (SELECT COUNT(DISTINCT a.student_id) FROM applications a WHERE a.status = 'SELECTED') AS unplaced_students,
        (SELECT ROUND(
            COUNT(DISTINCT CASE WHEN a.status = 'SELECTED' THEN a.student_id END) * 100.0 /
            NULLIF((SELECT COUNT(*) FROM students), 0), 2)
         FROM applications a) AS placement_rate,
        (SELECT COUNT(*) FROM companies WHERE is_active = TRUE) AS active_companies,
        (SELECT COUNT(*) FROM placement_drives WHERE is_active = TRUE) AS active_drives,
        (SELECT COUNT(*) FROM applications) AS total_applications;

    -- Result Set 2: Package Statistics
    SELECT
        ROUND(AVG(pd.package_lpa), 2) AS avg_package,
        MAX(pd.package_lpa) AS max_package,
        MIN(pd.package_lpa) AS min_package,
        ROUND(
            (SELECT AVG(pd2.package_lpa)
             FROM applications a2
             JOIN placement_drives pd2 ON a2.drive_id = pd2.id
             WHERE a2.status = 'SELECTED'), 2) AS avg_offered_package
    FROM placement_drives pd
    WHERE pd.is_active = TRUE;

    -- Result Set 3: Branch-wise Placement Stats
    SELECT
        s.branch,
        COUNT(DISTINCT s.id) AS total_students,
        COUNT(DISTINCT CASE WHEN a.status = 'SELECTED' THEN s.id END) AS placed_students,
        ROUND(AVG(s.cgpa), 2) AS avg_cgpa,
        COUNT(DISTINCT a.id) AS total_applications
    FROM students s
    LEFT JOIN applications a ON s.id = a.student_id
    GROUP BY s.branch
    ORDER BY placed_students DESC;

    -- Result Set 4: Company-wise Hiring Stats
    SELECT
        c.name AS company_name,
        c.industry,
        COUNT(DISTINCT pd.id) AS total_drives,
        ROUND(AVG(pd.package_lpa), 2) AS avg_package,
        COUNT(DISTINCT a.id) AS total_applications,
        COUNT(DISTINCT CASE WHEN a.status = 'SELECTED' THEN a.id END) AS selections
    FROM companies c
    LEFT JOIN placement_drives pd ON c.id = pd.company_id
    LEFT JOIN applications a ON pd.id = a.drive_id
    GROUP BY c.id, c.name, c.industry
    ORDER BY selections DESC;

    -- Result Set 5: Application Status Distribution
    SELECT
        status,
        COUNT(*) AS count,
        ROUND(COUNT(*) * 100.0 / NULLIF((SELECT COUNT(*) FROM applications), 0), 2) AS percentage
    FROM applications
    GROUP BY status
    ORDER BY count DESC;

    -- Result Set 6: ATS Score Distribution
    SELECT
        CASE
            WHEN overall_score >= 90 THEN '90-100 (Excellent)'
            WHEN overall_score >= 80 THEN '80-89 (Good)'
            WHEN overall_score >= 70 THEN '70-79 (Average)'
            WHEN overall_score >= 60 THEN '60-69 (Below Average)'
            ELSE 'Below 60 (Poor)'
        END AS score_range,
        COUNT(*) AS student_count,
        ROUND(AVG(overall_score), 2) AS avg_score_in_range
    FROM ats_results
    GROUP BY score_range
    ORDER BY MIN(overall_score) DESC;
END //

DELIMITER ;

-- ============================================================================
-- PROCEDURE 3: sp_get_eligible_drives
-- Returns all drives where a student meets academic eligibility criteria
-- Parameters:
--   p_student_id - The student ID to check eligibility for
-- ============================================================================
DROP PROCEDURE IF EXISTS sp_get_eligible_drives;

DELIMITER //

CREATE PROCEDURE sp_get_eligible_drives(
    IN p_student_id INT
)
BEGIN
    DECLARE v_cgpa DECIMAL(3,2);
    DECLARE v_backlogs INT;
    DECLARE v_branch VARCHAR(100);
    DECLARE v_grad_year INT;

    -- Get student details
    SELECT cgpa, active_backlogs, branch, graduation_year
    INTO v_cgpa, v_backlogs, v_branch, v_grad_year
    FROM students
    WHERE id = p_student_id;

    IF v_cgpa IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Student not found.';
    END IF;

    -- Return eligible drives with eligibility details
    SELECT
        pd.id AS drive_id,
        c.name AS company_name,
        c.logo_path AS company_logo,
        pd.job_role,
        pd.package_lpa,
        pd.job_location,
        pd.min_cgpa,
        pd.max_backlogs,
        pd.eligible_branches,
        pd.graduation_year AS required_grad_year,
        pd.ats_min_score,
        pd.application_deadline,
        pd.drive_date,
        pd.status AS drive_status,
        -- Eligibility checks
        CASE WHEN v_cgpa >= pd.min_cgpa THEN 'YES' ELSE 'NO' END AS cgpa_eligible,
        CASE WHEN v_backlogs <= pd.max_backlogs THEN 'YES' ELSE 'NO' END AS backlogs_eligible,
        CASE
            WHEN pd.eligible_branches IS NULL OR pd.eligible_branches = '' THEN 'YES'
            WHEN FIND_IN_SET(v_branch, REPLACE(pd.eligible_branches, ' ', '')) > 0 THEN 'YES'
            ELSE 'NO'
        END AS branch_eligible,
        CASE
            WHEN pd.graduation_year IS NULL OR pd.graduation_year = 0 THEN 'YES'
            WHEN pd.graduation_year = v_grad_year THEN 'YES'
            ELSE 'NO'
        END AS grad_year_eligible,
        -- Overall eligibility
        CASE
            WHEN v_cgpa >= pd.min_cgpa
                 AND v_backlogs <= pd.max_backlogs
                 AND (pd.eligible_branches IS NULL
                      OR pd.eligible_branches = ''
                      OR FIND_IN_SET(v_branch, REPLACE(pd.eligible_branches, ' ', '')) > 0)
                 AND (pd.graduation_year IS NULL
                      OR pd.graduation_year = 0
                      OR pd.graduation_year = v_grad_year)
            THEN 'ELIGIBLE'
            ELSE 'NOT_ELIGIBLE'
        END AS overall_eligibility,
        -- Check if already applied
        (SELECT CASE WHEN COUNT(*) > 0 THEN 'YES' ELSE 'NO' END
         FROM applications a
         WHERE a.student_id = p_student_id AND a.drive_id = pd.id) AS already_applied,
        -- Application count and positions remaining
        (SELECT COUNT(*) FROM applications a WHERE a.drive_id = pd.id) AS current_applications,
        pd.max_positions,
        CASE
            WHEN pd.max_positions > 0 THEN
                pd.max_positions - (SELECT COUNT(*) FROM applications a WHERE a.drive_id = pd.id AND a.status = 'SELECTED')
            ELSE -1
        END AS positions_remaining
    FROM placement_drives pd
    JOIN companies c ON pd.company_id = c.id
    WHERE pd.is_active = TRUE
      AND pd.application_deadline > NOW()
      AND pd.status IN ('UPCOMING', 'ONGOING')
      AND c.is_active = TRUE
      -- Academic eligibility criteria
      AND v_cgpa >= pd.min_cgpa
      AND v_backlogs <= pd.max_backlogs
      AND (pd.eligible_branches IS NULL
           OR pd.eligible_branches = ''
           OR FIND_IN_SET(v_branch, REPLACE(pd.eligible_branches, ' ', '')) > 0)
      AND (pd.graduation_year IS NULL
           OR pd.graduation_year = 0
           OR pd.graduation_year = v_grad_year)
    ORDER BY pd.package_lpa DESC, pd.application_deadline ASC;

    -- Also return student summary for context
    SELECT
        p_student_id AS student_id,
        s.full_name,
        s.branch,
        v_cgpa AS cgpa,
        v_backlogs AS active_backlogs,
        v_grad_year AS graduation_year,
        (SELECT COUNT(*) FROM applications a WHERE a.student_id = p_student_id) AS existing_applications
    FROM students s
    WHERE s.id = p_student_id;
END //

DELIMITER ;

SELECT 'All stored procedures created successfully!' AS status;
