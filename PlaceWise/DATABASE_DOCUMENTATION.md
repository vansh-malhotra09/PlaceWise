# PlaceWise Database Architecture & Specification

## 1. Overview

**Database Name:** `placewise_db`  
**Engine:** MySQL 8.x (InnoDB, `utf8mb4`, `utf8mb4_unicode_ci`)  
**Connectivity:** Java Database Connectivity (JDBC) using MySQL Connector/J 8.3.0  
**Pool Implementation:** Custom thread-safe `DatabaseConnection` connection pool (blocking queue with configurable size).

---

## 2. Table Catalog (16 Relational Tables)

### 1. `users`
Central authentication store for both Students and Administrators.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | User identifier |
| `email` | VARCHAR(255) | UNIQUE, NOT NULL | University or work email |
| `password_hash` | VARCHAR(255) | NOT NULL | Salted BCrypt password hash |
| `role` | ENUM('STUDENT','ADMIN') | NOT NULL | Role-based authorization |
| `is_active` | BOOLEAN | NOT NULL DEFAULT TRUE | Account state |
| `created_at` | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP | Creation timestamp |
| `updated_at` | DATETIME | NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE | Last modification |
| `last_login` | DATETIME | NULL | Timestamp of last successful sign-in |

### 2. `students`
Profile records for registered university candidates.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Student profile ID |
| `user_id` | INT | FOREIGN KEY (users.id) ON DELETE CASCADE | Associated user ID |
| `full_name` | VARCHAR(255) | NOT NULL | Candidate legal name |
| `registration_number` | VARCHAR(50) | UNIQUE | University Roll/Reg No |
| `phone` | VARCHAR(20) | NULL | Contact mobile number |
| `university` | VARCHAR(255) | DEFAULT 'Chitkara University' | Institution name |
| `branch` | VARCHAR(100) | INDEX | Engineering department (CSE, IT, ECE, ME) |
| `graduationYear` | INT | INDEX | Passing out batch year |
| `cgpa` | DECIMAL(3,2) | INDEX | Cumulative GPA (0.00 - 10.00) |
| `active_backlogs` | INT | DEFAULT 0 | Count of uncleared subjects |
| `technical_skills` | TEXT | NULL | Comma-separated technical skills |
| `projects` | TEXT | NULL | Project descriptions and tech stacks |
| `certifications` | TEXT | NULL | Professional certificates |
| `profile_completion` | INT | DEFAULT 0 | Computed profile completion (0-100%) |

### 3. `companies`
Corporate placement partners.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Company identifier |
| `name` | VARCHAR(255) | NOT NULL, INDEX | Company legal name |
| `industry` | VARCHAR(100) | INDEX | Business sector |
| `website` | VARCHAR(500) | NULL | Company portal |
| `logo_path` | VARCHAR(500) | NULL | Local icon/logo asset |
| `description` | TEXT | NULL | Company profile overview |
| `headquarters` | VARCHAR(255) | NULL | Operating headquarters city |
| `is_active` | BOOLEAN | DEFAULT TRUE | Partner activity status |

### 4. `placement_drives`
Specific job openings and hiring criteria announced by partner companies.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Drive ID |
| `company_id` | INT | FOREIGN KEY (companies.id) ON DELETE CASCADE | Sponsoring company |
| `job_role` | VARCHAR(255) | NOT NULL | Position title |
| `job_description` | TEXT | NULL | Job details and requirements |
| `package_lpa` | DECIMAL(5,2) | NOT NULL | Annual CTC in Lakhs Per Annum |
| `job_location` | VARCHAR(255) | NULL | Work location |
| `min_cgpa` | DECIMAL(3,2) | DEFAULT 0.00 | Academic cutoff CGPA |
| `max_backlogs` | INT | DEFAULT 0 | Maximum allowable backlogs |
| `eligible_branches` | TEXT | NULL | Permitted branches (e.g. 'CSE, IT') |
| `graduation_year` | INT | NULL | Target graduation batch |
| `ats_min_score` | INT | DEFAULT 70 | Screening borderline threshold |
| `application_deadline` | DATETIME | INDEX | Application cutoff timestamp |
| `is_active` | BOOLEAN | DEFAULT TRUE | Drive active status |
| `status` | ENUM('UPCOMING','ONGOING','COMPLETED','CANCELLED') | DEFAULT 'UPCOMING' | Drive status |

### 5. `skills`
Master technical skills dictionary.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Skill ID |
| `name` | VARCHAR(100) | UNIQUE, NOT NULL | Skill title (e.g., Java, Spring Boot) |
| `category` | VARCHAR(50) | NULL | Grouping (Language, Framework, Database) |

### 6. `student_skills`
Many-to-many relationship linking students with self-reported skills and proficiency levels.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Mapping ID |
| `student_id` | INT | FOREIGN KEY (students.id) ON DELETE CASCADE | Student reference |
| `skill_id` | INT | FOREIGN KEY (skills.id) ON DELETE CASCADE | Skill reference |
| `proficiency_level` | ENUM('BEGINNER','INTERMEDIATE','ADVANCED','EXPERT') | DEFAULT 'INTERMEDIATE' | Proficiency |

### 7. `drive_skills`
Mandatory technical skills required for a specific placement drive.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Mapping ID |
| `drive_id` | INT | FOREIGN KEY (placement_drives.id) ON DELETE CASCADE | Drive reference |
| `skill_id` | INT | FOREIGN KEY (skills.id) ON DELETE CASCADE | Skill reference |
| `is_mandatory` | BOOLEAN | DEFAULT TRUE | True if prerequisite |

### 8. `drive_keywords`
Keywords and phrases utilized by the ATS engine for text screening.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Keyword mapping ID |
| `drive_id` | INT | FOREIGN KEY (placement_drives.id) ON DELETE CASCADE | Associated drive |
| `keyword` | VARCHAR(255) | NOT NULL | Keyword phrase |
| `weight` | DECIMAL(3,2) | DEFAULT 1.00 | Scoring multiplier |
| `category` | ENUM('TECHNICAL','SOFT_SKILL','TOOL','FRAMEWORK','CERTIFICATION','OTHER') | Grouping | Category |

### 9. `resumes`
Stores uploaded PDF/DOCX document metadata, local file paths, and extracted plain text.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Resume ID |
| `student_id` | INT | FOREIGN KEY (students.id) ON DELETE CASCADE | Student owner |
| `file_name` | VARCHAR(255) | NOT NULL | Original uploaded filename |
| `file_path` | VARCHAR(500) | NOT NULL | Local storage disk path |
| `file_type` | ENUM('PDF','DOCX') | NOT NULL | File format |
| `file_size` | BIGINT | NOT NULL | File size in bytes |
| `extracted_text` | LONGTEXT | NOT NULL | Full extracted document text |
| `version` | INT | DEFAULT 1 | Historical version number |
| `is_current` | BOOLEAN | DEFAULT TRUE | Current active resume flag |

### 10. `ats_results`
Scores, category breakdowns, keyword detections, and eligibility conclusions from ATS analysis.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Result ID |
| `student_id` | INT | FOREIGN KEY (students.id) ON DELETE CASCADE | Student analyzed |
| `resume_id` | INT | FOREIGN KEY (resumes.id) ON DELETE CASCADE | Resume version |
| `drive_id` | INT | FOREIGN KEY (placement_drives.id) ON DELETE CASCADE | Target drive |
| `overall_score` | INT | NOT NULL (0-100) | Final ATS score |
| `skills_score` | DECIMAL(5,2) | Weight 35% | Technical skills sub-score |
| `keywords_score` | DECIMAL(5,2) | Weight 25% | Keyword matching sub-score |
| `projects_score` | DECIMAL(5,2) | Weight 15% | Relevant projects sub-score |
| `education_score` | DECIMAL(5,2) | Weight 10% | Education sub-score |
| `certifications_score` | DECIMAL(5,2) | Weight 5% | Certifications sub-score |
| `completeness_score` | DECIMAL(5,2) | Weight 10% | Completeness sub-score |
| `matched_keywords` | TEXT | NULL | Comma-separated matched terms |
| `missing_keywords` | TEXT | NULL | Comma-separated missing terms |
| `detected_skills` | TEXT | NULL | All detected technical skills |
| `is_eligible` | BOOLEAN | DEFAULT FALSE | ATS borderline verdict |
| `borderline_used` | INT | DEFAULT 70 | Borderline threshold applied |
| `eligibility_reasons` | TEXT | NULL | Specific verdict explanation |

### 11. `ats_keywords`
Granular record of individual keyword match status per ATS scan.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Row ID |
| `ats_result_id` | INT | FOREIGN KEY (ats_results.id) ON DELETE CASCADE | Parent ATS result |
| `keyword` | VARCHAR(255) | NOT NULL | Evaluated keyword |
| `is_matched` | BOOLEAN | DEFAULT FALSE | Match status |

### 12. `ats_score_breakdown`
Six pillar breakdown entries per ATS analysis.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Row ID |
| `ats_result_id` | INT | FOREIGN KEY (ats_results.id) ON DELETE CASCADE | Parent ATS result |
| `category` | VARCHAR(50) | NOT NULL | Pillar name |
| `max_score` | DECIMAL(5,2) | NOT NULL | Maximum possible |
| `achieved_score` | DECIMAL(5,2) | NOT NULL | Achieved score |
| `details` | TEXT | NULL | Pillar explanation |

### 13. `resume_suggestions`
Personalized improvement recommendations generated by the Resume Coach.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Suggestion ID |
| `ats_result_id` | INT | FOREIGN KEY (ats_results.id) ON DELETE CASCADE | Associated analysis |
| `student_id` | INT | FOREIGN KEY (students.id) ON DELETE CASCADE | Target student |
| `category` | ENUM('SKILLS','PROJECTS','EDUCATION','CERTIFICATIONS','FORMATTING') | Category |
| `suggestion` | TEXT | NOT NULL | Actionable advice |
| `priority` | ENUM('HIGH','MEDIUM','LOW') | DEFAULT 'MEDIUM' | Importance |
| `is_completed` | BOOLEAN | DEFAULT FALSE | Checklist state |

### 14. `applications`
Placement applications submitted by eligible students for specific drives.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Application ID |
| `student_id` | INT | FOREIGN KEY (students.id) ON DELETE CASCADE | Applicant |
| `drive_id` | INT | FOREIGN KEY (placement_drives.id) ON DELETE CASCADE | Applied drive |
| `ats_result_id` | INT | FOREIGN KEY (ats_results.id) ON DELETE SET NULL | ATS score at submission |
| `status` | ENUM('APPLIED','UNDER_REVIEW','SHORTLISTED','INTERVIEW_SCHEDULED','SELECTED','REJECTED') | DEFAULT 'APPLIED' | Status |
| `applied_at` | DATETIME | DEFAULT CURRENT_TIMESTAMP | Submission timestamp |
| `interview_date` | DATETIME | NULL | Scheduled interview timestamp |
| `remarks` | TEXT | NULL | Admin feedback / interview details |

### 15. `notifications`
System announcements and student alert dispatches.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Notification ID |
| `user_id` | INT | FOREIGN KEY (users.id) ON DELETE CASCADE | Recipient |
| `title` | VARCHAR(255) | NOT NULL | Alert subject |
| `message` | TEXT | NOT NULL | Alert message content |
| `type` | ENUM('INFO','SUCCESS','WARNING','ERROR','APPLICATION_UPDATE','DRIVE_ANNOUNCEMENT','ATS_RESULT') | Notification category |
| `is_read` | BOOLEAN | DEFAULT FALSE | Read receipt |

### 16. `admin_settings`
Global system parameters and configurable thresholds.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | INT AUTO_INCREMENT | PRIMARY KEY | Setting ID |
| `setting_key` | VARCHAR(100) | UNIQUE, NOT NULL | Parameter key (e.g. `ats.default.borderline`) |
| `setting_value` | TEXT | NOT NULL | Parameter value (e.g. `70`) |

---

## 3. Database Views

1. **`view_student_profiles`**: Enriches student records by joining `users` and computing profile completion and account status.
2. **`view_active_placement_drives`**: Joins active `placement_drives` with `companies` and sorts by application deadline.
3. **`view_student_applications`**: Comprehensive view of submitted applications, joining student names, company names, job roles, packages, and ATS scores.
4. **`view_placement_statistics`**: Aggregates placement counts, median packages, and conversion rates.
5. **`view_ats_results`**: Joins ATS screening scores with candidate and drive details.

---

## 4. Stored Procedures

1. **`sp_update_application_status(p_app_id, p_new_status, p_remarks)`**: Updates the application lifecycle status, records administrative feedback, and dispatches an automated notification to the candidate's portal.
2. **`sp_get_placement_statistics()`**: Executes multi-table aggregates returning total students, companies, placed candidates, average package, and placement rate in a single roundtrip.
3. **`sp_get_eligible_drives(p_student_id)`**: Filters active drives meeting student academic requirements (CGPA, backlogs, branch, deadline).
