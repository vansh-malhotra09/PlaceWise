# PlaceWise Project Documentation

## 1. Problem Statement & Objectives

### 1.1 The Campus Placement Challenge
University placement cells manage hundreds of student applicants across dozens of hiring companies each semester. Each recruiter enforces distinct academic cutoffs, branch restrictions, and skill expectations. Traditional placement workflows rely heavily on manual spreadsheet tracking, leading to:
- Mismatched applications sent to recruiters.
- Overwhelmed placement coordinators manually reading PDF resumes.
- Lack of transparency: students do not know why their profiles were rejected or how to improve their resumes.
- Time-consuming data aggregation for university placement reports and NIRF accreditation.

### 1.2 PlaceWise Objectives
1. **Automated ATS Resume Screening:** Parse candidate resumes natively (PDF and Word DOCX) and perform deterministic keyword and skill scoring against job descriptions.
2. **Strict Dual-Tier Eligibility Enforcement:** Combine automated ATS matching with academic criteria (CGPA cutoffs, backlog limits, eligible branches, and deadlines) to unlock opportunities only for verified candidates.
3. **Personalized Resume Coaching:** Provide actionable advice across Skills, Projects, Education, Certifications, and Formatting to empower students to improve their resumes systematically.
4. **End-to-End Application Lifecycle Management:** Support stage-by-stage application progression (Applied → Under Review → Shortlisted → Interview Scheduled → Selected / Rejected) with instant notification dispatch.
5. **Actionable University Analytics:** Real-time dashboards visualizing placement conversion rates, branch-wise recruitment, package distributions, and ATS trends using JFreeChart.

---

## 2. Java Syllabus Concepts Demonstrated

PlaceWise was intentionally engineered to demonstrate standard and advanced **Programming in Java** syllabus concepts naturally:

### 2.1 Object-Oriented Programming (OOP)
- **Encapsulation:** All 17 model entities (e.g., `Student`, `PlacementDrive`, `Resume`, `ATSResult`) maintain strictly private fields accessible exclusively through validated getters and setters.
- **Inheritance:** `BaseDAO` serves as the foundational parent for all 12 JDBC DAOs, inheriting connection pool access, statement lifecycle management, and cleanup routines. Custom exception hierarchy inherits from `PlaceWiseException` which extends `RuntimeException`.
- **Polymorphism & Abstraction:** The `ResumeParser` interface defines `extractText(File)` and `supports(String)`. `PDFResumeParser` (Apache PDFBox) and `DOCXResumeParser` (Apache POI) implement this interface polymorphically, instantiated via `ResumeParserFactory`.

### 2.2 Collections Framework
- **`ArrayList`**: Dynamic lists for query results, matched/missing keywords, and UI card grids.
- **`HashMap` & `ConcurrentHashMap`**: In-memory caching, section extraction, and the fallback data store (`MockDataStore`).
- **`TreeSet` & `HashSet`**: `TreeSet` with case-insensitive comparator for duplicate keyword elimination (`String.CASE_INSENSITIVE_ORDER`) and fast $O(1)$ keyword membership testing.
- **`LinkedHashMap`**: Preserves insertion order for resume section detection and breakdown pillar reporting.
- **`Comparator` & `Comparable`**: Custom sorting of placement drives by package/deadline and student resumes by version.

### 2.3 Multithreading & Concurrency
- **Thread Safety in Connection Pool:** `DatabaseConnection` uses `ArrayBlockingQueue<Connection>` and double-checked locking singleton pattern to ensure thread-safe connection distribution.
- **Responsive Swing UI (Background Workers):** Long-running operations such as PDF/DOCX text extraction, ATS n-gram text scanning, and database transactions execute off the Event Dispatch Thread (EDT) using `SwingWorker<T, V>`, ensuring zero GUI freezes during heavy analysis.

### 2.4 Java Database Connectivity (JDBC)
- **PreparedStatement Everywhere:** Every SQL query uses parameterized `PreparedStatement` to eliminate SQL injection vulnerabilities and optimize query plan caching.
- **Connection Pooling:** Pool reuses open database connections rather than creating expensive TCP connections on each query.
- **Transaction Management:** Multi-table insert sequences (e.g., creating placement drives alongside required skills and keywords, or ATS results alongside breakdowns) execute within `conn.setAutoCommit(false)` with explicit `commit()` and `rollback()` handling.

### 2.5 Functional Programming & Streams API
- **Stream Filtering & Mapping:** Complex multi-parameter filtering of placement drives by salary bracket, CGPA, and engineering branch using `.stream().filter(...).collect(Collectors.toList())`.
- **Keyword Counting & Reduction:** ATS scoring calculates keyword matches, token n-grams, and section hits using functional lambda expressions (`.stream().filter(k -> text.contains(k)).count()`).
- **Optional<T>:** DAOs return `Optional<T>` to force safe null-handling in service layers.

### 2.6 Exception Handling
- **Structured Exception Hierarchy:** `PlaceWiseException` extends `RuntimeException` with machine-readable error codes. Subclasses include `AuthenticationException`, `DatabaseException`, `ValidationException`, `ResumeProcessingException`, `ATSAnalysisException`, and `EligibilityException`.
- **Defensive Resource Cleanup:** Java `try-with-resources` and custom `closeQuietly` routines ensure `ResultSet`, `PreparedStatement`, `PDDocument`, and `XWPFDocument` handles are closed even on error.

### 2.7 File Handling & I/O
- **PDF Extraction:** Apache PDFBox 3.x `Loader.loadPDF()` and `PDFTextStripper` extract multi-page textual resume layouts.
- **DOCX Extraction:** Apache POI `XWPFWordExtractor` parses structured Word XML packages.
- **Storage Preservation:** Uploaded resumes are copied with unique UUID filenames to a dedicated storage repository (`resumes/`) while version numbers increment in the database.
- **CSV Data Export:** Integrated OpenCSV generates standard RFC 4180 CSV files for student records and placement results.

---

## 3. The PlaceWise ATS Scoring Algorithm

The ATS engine evaluates candidate resumes against selected placement drive requirements across six weighted pillars totaling 100 points:

$$\text{Final ATS Score} = \sum (\text{Pillar Score} \times \text{Weight})$$

```
┌─────────────────────────────────┬────────┬────────────────────────────────────────┐
│ Pillar Category                 │ Weight │ Evaluation Technique                   │
├─────────────────────────────────┼────────┼────────────────────────────────────────┤
│ 1. Technical Skills Matching    │  35%   │ Normalized substring & token matching   │
│ 2. Required Keywords            │  25%   │ Drive-specific technical & soft terms  │
│ 3. Relevant Projects            │  15%   │ Tech stack alignment & action verbs    │
│ 4. Education Requirements       │  10%   │ Degree, university & CGPA references   │
│ 5. Certifications               │   5%   │ Recognized vendor credentials           │
│ 6. Resume Completeness          │  10%   │ Contact details, word count & layout   │
├─────────────────────────────────┼────────┼────────────────────────────────────────┤
│ TOTAL                           │ 100%   │ Score Range: 0 to 100                  │
└─────────────────────────────────┴────────┴────────────────────────────────────────┘
```

### Eligibility Logic:
1. **ATS Pass:** $\text{ATS Score} \ge \text{Configured Borderline}$ (default 70/100).
2. **Academic Verification:**
   - $\text{Student CGPA} \ge \text{Drive Min CGPA}$
   - $\text{Active Backlogs} \le \text{Drive Max Backlogs}$
   - $\text{Student Branch} \in \text{Drive Eligible Branches}$
   - $\text{Graduation Year} = \text{Drive Graduation Year}$
   - $\text{Current Date} \le \text{Application Deadline}$
3. **Verdict:**
   - If ALL satisfied $\rightarrow$ **ELIGIBLE**: Candidate can apply and access the "Eligible Companies" portal.
   - If ANY fails $\rightarrow$ **NOT ELIGIBLE**: Candidate receives explicit itemized feedback detailing exact reasons for ineligibility.
