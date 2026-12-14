# PlaceWise Entity-Relationship (ER) Diagram

The following Mermaid entity-relationship diagram illustrates the database architecture, table relationships, foreign key constraints, and cardinalities of the `placewise_db` schema:

```mermaid
erDiagram
    USERS ||--o| STUDENTS : "has profile"
    USERS ||--o{ NOTIFICATIONS : "receives"
    USERS ||--o{ ADMIN_SETTINGS : "configures"

    COMPANIES ||--o{ PLACEMENT_DRIVES : "sponsors"

    PLACEMENT_DRIVES ||--o{ DRIVE_SKILLS : "requires"
    PLACEMENT_DRIVES ||--o{ DRIVE_KEYWORDS : "indexes"
    PLACEMENT_DRIVES ||--o{ APPLICATIONS : "receives"
    PLACEMENT_DRIVES ||--o{ ATS_RESULTS : "analyzed against"

    SKILLS ||--o{ STUDENT_SKILLS : "master of"
    SKILLS ||--o{ DRIVE_SKILLS : "demanded in"

    STUDENTS ||--o{ STUDENT_SKILLS : "possesses"
    STUDENTS ||--o{ RESUMES : "uploads"
    STUDENTS ||--o{ ATS_RESULTS : "scanned for"
    STUDENTS ||--o{ APPLICATIONS : "submits"
    STUDENTS ||--o{ RESUME_SUGGESTIONS : "receives"

    RESUMES ||--o{ ATS_RESULTS : "evaluated in"

    ATS_RESULTS ||--o{ ATS_KEYWORDS : "matches"
    ATS_RESULTS ||--o{ ATS_SCORE_BREAKDOWN : "details"
    ATS_RESULTS ||--o{ RESUME_SUGGESTIONS : "generates"
    ATS_RESULTS ||--o| APPLICATIONS : "qualifies"

    USERS {
        int id PK
        string email UK
        string password_hash
        enum role "STUDENT, ADMIN"
        boolean is_active
        datetime created_at
        datetime last_login
    }

    STUDENTS {
        int id PK
        int user_id FK
        string full_name
        string registration_number UK
        string phone
        string university
        string branch
        int graduation_year
        decimal cgpa
        int active_backlogs
        text technical_skills
        text projects
        text certifications
        int profile_completion
    }

    COMPANIES {
        int id PK
        string name
        string industry
        string website
        string headquarters
        boolean is_active
    }

    PLACEMENT_DRIVES {
        int id PK
        int company_id FK
        string job_role
        decimal package_lpa
        string job_location
        decimal min_cgpa
        int max_backlogs
        string eligible_branches
        int graduation_year
        int ats_min_score
        datetime application_deadline
        boolean is_active
        enum status
    }

    RESUMES {
        int id PK
        int student_id FK
        string file_name
        string file_path
        enum file_type "PDF, DOCX"
        bigint file_size
        longtext extracted_text
        int version
        boolean is_current
        datetime uploaded_at
    }

    ATS_RESULTS {
        int id PK
        int student_id FK
        int resume_id FK
        int drive_id FK
        int overall_score
        decimal skills_score
        decimal keywords_score
        decimal projects_score
        decimal education_score
        decimal certifications_score
        decimal completeness_score
        boolean is_eligible
        int borderline_used
        datetime analyzed_at
    }

    APPLICATIONS {
        int id PK
        int student_id FK
        int drive_id FK
        int ats_result_id FK
        enum status "APPLIED, UNDER_REVIEW, SHORTLISTED, INTERVIEW_SCHEDULED, SELECTED, REJECTED"
        datetime applied_at
        datetime interview_date
        text remarks
    }

    NOTIFICATIONS {
        int id PK
        int user_id FK
        string title
        text message
        enum type
        boolean is_read
        datetime created_at
    }

    RESUME_SUGGESTIONS {
        int id PK
        int ats_result_id FK
        int student_id FK
        enum category "SKILLS, PROJECTS, EDUCATION, CERTIFICATIONS, FORMATTING"
        text suggestion
        enum priority "HIGH, MEDIUM, LOW"
        boolean is_completed
    }
```

---

## Relationship Summary
1. **User to Student (1 : 1):** Each student profile maps strictly to one user authentication account.
2. **Company to Placement Drives (1 : N):** A corporate partner can host multiple placement drives for different job roles and graduation batches.
3. **Student to Resumes (1 : N):** Students can upload revised versions over time; PlaceWise increments the `version` attribute and maintains historical files.
4. **Placement Drive to Applications (1 : N):** Multiple candidates apply to a drive. Duplicate applications by the same student for the same drive are rejected via a unique constraint `UNIQUE KEY uk_student_drive (student_id, drive_id)`.
5. **Resume to ATS Result (1 : N):** A single resume can be analyzed against multiple placement drives.
6. **ATS Result to Score Breakdown (1 : 6):** Each analysis automatically creates six breakdown records corresponding to the six evaluation pillars.
