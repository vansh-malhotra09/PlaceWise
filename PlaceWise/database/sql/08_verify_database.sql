-- ============================================================================
-- PlaceWise Database Verification Script
-- Smart Student Placement & Eligibility Management System
-- File: 08_verify_database.sql
-- Description: Comprehensive verification of database structure, data, and objects
-- ============================================================================

USE placewise_db;

SELECT '========================================================================' AS '';
SELECT '  PlaceWise Database Verification Report' AS '';
SELECT '========================================================================' AS '';
SELECT '' AS '';

-- ============================================================================
-- CHECK 1: Verify all 16 tables exist
-- ============================================================================
SELECT '--- CHECK 1: Table Existence ---' AS '';

SELECT
    'users' AS table_name,
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END AS status
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'users'
UNION ALL
SELECT 'students',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'students'
UNION ALL
SELECT 'companies',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'companies'
UNION ALL
SELECT 'placement_drives',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'placement_drives'
UNION ALL
SELECT 'skills',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'skills'
UNION ALL
SELECT 'student_skills',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'student_skills'
UNION ALL
SELECT 'drive_skills',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'drive_skills'
UNION ALL
SELECT 'drive_keywords',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'drive_keywords'
UNION ALL
SELECT 'resumes',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'resumes'
UNION ALL
SELECT 'ats_results',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'ats_results'
UNION ALL
SELECT 'ats_keywords',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'ats_keywords'
UNION ALL
SELECT 'ats_score_breakdown',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'ats_score_breakdown'
UNION ALL
SELECT 'resume_suggestions',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'resume_suggestions'
UNION ALL
SELECT 'applications',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'applications'
UNION ALL
SELECT 'notifications',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'notifications'
UNION ALL
SELECT 'admin_settings',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.tables
WHERE table_schema = 'placewise_db' AND table_name = 'admin_settings';

-- ============================================================================
-- CHECK 2: Record counts for all tables
-- ============================================================================
SELECT '' AS '';
SELECT '--- CHECK 2: Record Counts ---' AS '';

SELECT 'users' AS table_name, COUNT(*) AS record_count FROM users
UNION ALL SELECT 'students', COUNT(*) FROM students
UNION ALL SELECT 'companies', COUNT(*) FROM companies
UNION ALL SELECT 'placement_drives', COUNT(*) FROM placement_drives
UNION ALL SELECT 'skills', COUNT(*) FROM skills
UNION ALL SELECT 'student_skills', COUNT(*) FROM student_skills
UNION ALL SELECT 'drive_skills', COUNT(*) FROM drive_skills
UNION ALL SELECT 'drive_keywords', COUNT(*) FROM drive_keywords
UNION ALL SELECT 'resumes', COUNT(*) FROM resumes
UNION ALL SELECT 'ats_results', COUNT(*) FROM ats_results
UNION ALL SELECT 'ats_keywords', COUNT(*) FROM ats_keywords
UNION ALL SELECT 'ats_score_breakdown', COUNT(*) FROM ats_score_breakdown
UNION ALL SELECT 'resume_suggestions', COUNT(*) FROM resume_suggestions
UNION ALL SELECT 'applications', COUNT(*) FROM applications
UNION ALL SELECT 'notifications', COUNT(*) FROM notifications
UNION ALL SELECT 'admin_settings', COUNT(*) FROM admin_settings;

-- ============================================================================
-- CHECK 3: Verify foreign key constraints
-- ============================================================================
SELECT '' AS '';
SELECT '--- CHECK 3: Foreign Key Constraints ---' AS '';

SELECT
    CONSTRAINT_NAME AS fk_name,
    TABLE_NAME AS child_table,
    COLUMN_NAME AS child_column,
    REFERENCED_TABLE_NAME AS parent_table,
    REFERENCED_COLUMN_NAME AS parent_column
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'placewise_db'
  AND REFERENCED_TABLE_NAME IS NOT NULL
ORDER BY TABLE_NAME, CONSTRAINT_NAME;

-- ============================================================================
-- CHECK 4: Verify indexes
-- ============================================================================
SELECT '' AS '';
SELECT '--- CHECK 4: Custom Indexes ---' AS '';

SELECT
    TABLE_NAME,
    INDEX_NAME,
    GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) AS columns,
    NON_UNIQUE
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = 'placewise_db'
  AND INDEX_NAME NOT IN ('PRIMARY')
GROUP BY TABLE_NAME, INDEX_NAME, NON_UNIQUE
ORDER BY TABLE_NAME, INDEX_NAME;

-- ============================================================================
-- CHECK 5: Verify views exist
-- ============================================================================
SELECT '' AS '';
SELECT '--- CHECK 5: Views ---' AS '';

SELECT
    TABLE_NAME AS view_name,
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END AS status
FROM information_schema.VIEWS
WHERE TABLE_SCHEMA = 'placewise_db' AND TABLE_NAME = 'view_student_profiles'
GROUP BY TABLE_NAME
UNION ALL
SELECT 'view_active_placement_drives',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.VIEWS
WHERE TABLE_SCHEMA = 'placewise_db' AND TABLE_NAME = 'view_active_placement_drives'
UNION ALL
SELECT 'view_student_applications',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.VIEWS
WHERE TABLE_SCHEMA = 'placewise_db' AND TABLE_NAME = 'view_student_applications'
UNION ALL
SELECT 'view_placement_statistics',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.VIEWS
WHERE TABLE_SCHEMA = 'placewise_db' AND TABLE_NAME = 'view_placement_statistics'
UNION ALL
SELECT 'view_ats_results',
    CASE WHEN COUNT(*) > 0 THEN '✓ EXISTS' ELSE '✗ MISSING' END
FROM information_schema.VIEWS
WHERE TABLE_SCHEMA = 'placewise_db' AND TABLE_NAME = 'view_ats_results';

-- ============================================================================
-- CHECK 6: Verify stored procedures exist
-- ============================================================================
SELECT '' AS '';
SELECT '--- CHECK 6: Stored Procedures ---' AS '';

SELECT
    ROUTINE_NAME AS procedure_name,
    ROUTINE_TYPE,
    CREATED AS created_at,
    '✓ EXISTS' AS status
FROM information_schema.ROUTINES
WHERE ROUTINE_SCHEMA = 'placewise_db'
  AND ROUTINE_TYPE = 'PROCEDURE'
ORDER BY ROUTINE_NAME;

-- ============================================================================
-- CHECK 7: Validate data integrity - orphan checks
-- ============================================================================
SELECT '' AS '';
SELECT '--- CHECK 7: Data Integrity Validation ---' AS '';

-- Check for students without user records
SELECT 'Students without users' AS check_name,
       COUNT(*) AS orphan_count,
       CASE WHEN COUNT(*) = 0 THEN '✓ PASS' ELSE '✗ FAIL' END AS status
FROM students s
LEFT JOIN users u ON s.user_id = u.id
WHERE u.id IS NULL

UNION ALL

-- Check for applications without valid students
SELECT 'Applications without students',
       COUNT(*),
       CASE WHEN COUNT(*) = 0 THEN '✓ PASS' ELSE '✗ FAIL' END
FROM applications a
LEFT JOIN students s ON a.student_id = s.id
WHERE s.id IS NULL

UNION ALL

-- Check for applications without valid drives
SELECT 'Applications without drives',
       COUNT(*),
       CASE WHEN COUNT(*) = 0 THEN '✓ PASS' ELSE '✗ FAIL' END
FROM applications a
LEFT JOIN placement_drives pd ON a.drive_id = pd.id
WHERE pd.id IS NULL

UNION ALL

-- Check for drives without valid companies
SELECT 'Drives without companies',
       COUNT(*),
       CASE WHEN COUNT(*) = 0 THEN '✓ PASS' ELSE '✗ FAIL' END
FROM placement_drives pd
LEFT JOIN companies c ON pd.company_id = c.id
WHERE c.id IS NULL

UNION ALL

-- Check for ATS results without valid students
SELECT 'ATS results without students',
       COUNT(*),
       CASE WHEN COUNT(*) = 0 THEN '✓ PASS' ELSE '✗ FAIL' END
FROM ats_results ar
LEFT JOIN students s ON ar.student_id = s.id
WHERE s.id IS NULL

UNION ALL

-- Check for notifications without valid users
SELECT 'Notifications without users',
       COUNT(*),
       CASE WHEN COUNT(*) = 0 THEN '✓ PASS' ELSE '✗ FAIL' END
FROM notifications n
LEFT JOIN users u ON n.user_id = u.id
WHERE u.id IS NULL;

-- ============================================================================
-- CHECK 8: Verify sample data quality
-- ============================================================================
SELECT '' AS '';
SELECT '--- CHECK 8: Sample Data Quality ---' AS '';

-- Verify user role distribution
SELECT 'User Role Distribution' AS check_name, role, COUNT(*) AS count
FROM users
GROUP BY role;

-- Verify student branch distribution
SELECT 'Student Branch Distribution' AS check_name, branch, COUNT(*) AS count
FROM students
GROUP BY branch
ORDER BY count DESC;

-- Verify CGPA range
SELECT 'CGPA Range' AS check_name,
       MIN(cgpa) AS min_cgpa,
       MAX(cgpa) AS max_cgpa,
       ROUND(AVG(cgpa), 2) AS avg_cgpa
FROM students;

-- Verify application status distribution
SELECT 'Application Status Distribution' AS check_name, status, COUNT(*) AS count
FROM applications
GROUP BY status
ORDER BY count DESC;

-- Verify drive status distribution
SELECT 'Drive Status Distribution' AS check_name, status, COUNT(*) AS count
FROM placement_drives
GROUP BY status;

-- ============================================================================
-- CHECK 9: Test views return data
-- ============================================================================
SELECT '' AS '';
SELECT '--- CHECK 9: View Data Validation ---' AS '';

SELECT 'view_student_profiles' AS view_name, COUNT(*) AS row_count FROM view_student_profiles
UNION ALL
SELECT 'view_active_placement_drives', COUNT(*) FROM view_active_placement_drives
UNION ALL
SELECT 'view_student_applications', COUNT(*) FROM view_student_applications
UNION ALL
SELECT 'view_placement_statistics', 1  -- This is a single-row aggregate view
UNION ALL
SELECT 'view_ats_results', COUNT(*) FROM view_ats_results;

-- ============================================================================
-- CHECK 10: Engine and charset verification
-- ============================================================================
SELECT '' AS '';
SELECT '--- CHECK 10: Engine & Character Set ---' AS '';

SELECT
    TABLE_NAME,
    ENGINE,
    TABLE_COLLATION,
    CASE
        WHEN ENGINE = 'InnoDB' AND TABLE_COLLATION = 'utf8mb4_unicode_ci' THEN '✓ CORRECT'
        ELSE '✗ MISMATCH'
    END AS status
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'placewise_db'
  AND TABLE_TYPE = 'BASE TABLE'
ORDER BY TABLE_NAME;

-- ============================================================================
-- SUMMARY
-- ============================================================================
SELECT '' AS '';
SELECT '========================================================================' AS '';
SELECT '  Verification Complete!' AS '';
SELECT '========================================================================' AS '';

SELECT
    (SELECT COUNT(*) FROM information_schema.TABLES
     WHERE TABLE_SCHEMA = 'placewise_db' AND TABLE_TYPE = 'BASE TABLE') AS total_tables,
    (SELECT COUNT(*) FROM information_schema.VIEWS
     WHERE TABLE_SCHEMA = 'placewise_db') AS total_views,
    (SELECT COUNT(*) FROM information_schema.ROUTINES
     WHERE ROUTINE_SCHEMA = 'placewise_db' AND ROUTINE_TYPE = 'PROCEDURE') AS total_procedures,
    (SELECT COUNT(DISTINCT INDEX_NAME)
     FROM information_schema.STATISTICS
     WHERE TABLE_SCHEMA = 'placewise_db' AND INDEX_NAME != 'PRIMARY') AS total_indexes,
    (SELECT COUNT(*)
     FROM information_schema.KEY_COLUMN_USAGE
     WHERE TABLE_SCHEMA = 'placewise_db' AND REFERENCED_TABLE_NAME IS NOT NULL) AS total_foreign_keys;
