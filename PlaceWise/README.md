# PlaceWise: Smart Student Placement, ATS Resume Screening & Eligibility Management System

> **Project Tagline:** *Your Skills. Your Eligibility. Your Career.*  
> **Course:** Programming in Java (University Evaluation Project)  
> **Institution:** Chitkara University, Punjab, India  
> **Version:** 1.0.0  
> **Build Tool:** Apache Maven 3.9+ | **Target JDK:** Java 17+  

---

## 📌 Executive Overview

**PlaceWise** is an enterprise-grade desktop software application architected in **Java 17 Swing** with **FlatLaf**, backed by **MySQL 8.x**, designed to modernize the campus placement ecosystem.

Traditional placement management systems suffer from high manual screening workloads, inaccurate student self-reporting, and opaque eligibility criteria. PlaceWise introduces:
1. **Real Deterministic ATS Resume Screening:** Extracts resume text using **Apache PDFBox 3.x** (for PDF) and **Apache POI 5.x** (for DOCX), compares against company job descriptions and required skills, and computes an objective score across six weighted categories (Technical Skills 35%, Required Keywords 25%, Relevant Projects 15%, Education 10%, Certifications 5%, Resume Completeness 10%).
2. **Automated Academic & Borderline Eligibility Engine:** Strict verification of CGPA, active backlogs, engineering branch, graduation year, application deadlines, and configurable ATS borderline thresholds (default 70/100).
3. **PlaceWise Resume Coach:** Personalized, actionable recommendations categorized by Skills, Projects, Education, Certifications, and Formatting, coupled with re-analysis score comparison charts using **JFreeChart**.
4. **Interactive Portals for Students & Administrators:** Modern, commercial-SaaS UI with FlatLaf styling, dark/light themes, KPI metric tiles, and real-time application tracking.

---

## 🛠 Technology Stack

| Component | Technology | Version | Purpose |
|---|---|---|---|
| **Programming Language** | Java (JDK) | 17+ (Tested on Java 26) | Core OOP & Business Logic |
| **GUI Framework** | Java Swing + FlatLaf | 3.4.1 | Premium SaaS Desktop Interface |
| **Database** | MySQL Server | 8.x | Relational Data Storage |
| **Database Connectivity** | JDBC + MySQL Connector/J | 8.3.0 | PreparedStatement Connection Pooling |
| **PDF Extraction** | Apache PDFBox | 3.0.1 | Native PDF Text Extraction |
| **DOCX Extraction** | Apache POI | 5.2.5 | Native Word Document Text Extraction |
| **Data Analytics & Charts** | JFreeChart | 1.5.4 | Visual KPIs, Trends & Score Charts |
| **Password Security** | jBCrypt | 0.4 | Salted BCrypt Hash Verification |
| **CSV Export** | OpenCSV | 5.9 | Candidate Records Export |
| **Testing Framework** | JUnit 5 | 5.10.2 | Automated Unit & Boundary Testing |
| **Build Automation** | Apache Maven | 3.9+ | Dependency & Uber JAR Assembly |

---

## 🔑 Demo Credentials

PlaceWise comes pre-loaded with comprehensive demo accounts covering every scenario for viva and software demonstration:

### 1. Student Demo Accounts (Password: `student123`)

| Full Name | University Email | Branch | CGPA | Backlogs | Scenario |
|---|---|---|---|---|---|
| **Aman Sharma** | `aman.sharma@chitkara.edu.in` | CSE | 8.85 | 0 | **High Achiever:** Meets all academic criteria & passes ATS screening for top-tier SDE drives (Google, Microsoft). |
| **Priya Verma** | `priya.verma@chitkara.edu.in` | CSE | 9.20 | 0 | **Top Ranker:** Highest CGPA, selected at Google SDE-1 (28.5 LPA). |
| **Rahul Gupta** | `rahul.gupta@chitkara.edu.in` | IT | 7.45 | 0 | **Moderate Student:** Eligible for mid-tier enterprise drives (TCS, Infosys). |
| **Rohan Mehra** | `rohan.mehra@chitkara.edu.in` | ME | 6.20 | 2 | **Academic Ineligibility Demo:** Fails criteria due to active backlogs & mechanical branch restriction. |
| **Ananya Singh** | `ananya.singh@chitkara.edu.in` | ECE | 8.10 | 0 | **Hardware / IoT Focus:** Demonstrates ECE branch eligibility for Deloitte & AWS. |

### 2. Administrator Demo Accounts (Password: `admin123`)

| Administrator Name | Email | Role | Scope |
|---|---|---|---|
| **System Admin** | `admin@placewise.com` | `ADMIN` | Global ATS borderline configuration, settings, company creation |
| **Placement Head** | `placement.head@chitkara.edu.in` | `ADMIN` | Application shortlisting, interview scheduling, analytics reports |

*Note: In the login window, click the **"Student Demo"** or **"Admin Demo"** quick-fill buttons to auto-populate credentials instantly.*

---

## 🚀 Installation & Running

### Prerequisites
- Java Development Kit (JDK) 17 or higher installed (`java -version`).
- (Optional) MySQL 8.x running on `localhost:3306`. If MySQL is stopped, PlaceWise runs automatically in high-fidelity demonstration mode using its embedded seed data store.

### Option A: Run Pre-Built Executable JAR (One-Click)
```bash
# Navigate to the project root
cd d:\PlaceWise

# Run the standalone executable uber JAR
java -jar target/placewise-1.0.0.jar
```

### Option B: Build and Run from Source with Maven
```bash
cd d:\PlaceWise

# Compile and run unit test suite
d:\apache-maven-3.9.6\bin\mvn.cmd test

# Compile and run application
d:\apache-maven-3.9.6\bin\mvn.cmd exec:java -Dexec.mainClass="com.placewise.PlaceWiseApp"
```

---

## 🗄️ MySQL Database Setup (Optional for Live Mode)

To connect PlaceWise to a live MySQL 8.x instance:
1. Open MySQL Workbench or terminal.
2. Execute the scripts in `database/sql/` in sequence:
   - `01_create_database.sql`
   - `02_create_tables.sql`
   - `03_insert_sample_data.sql`
   - `04_create_indexes.sql`
   - `05_create_views.sql`
   - `06_create_procedures.sql`
3. Verify credentials in `src/main/resources/db.properties` or set environment variables:
   ```env
   PLACEWISE_DB_URL=jdbc:mysql://localhost:3306/placewise_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
   PLACEWISE_DB_USER=root
   PLACEWISE_DB_PASS=your_password
   ```

---

## 🏛 Package Architecture

```
com.placewise
├── PlaceWiseApp.java             # Application Entrypoint & FlatLaf Setup
├── config/
│   └── AppConfig.java            # Properties loader & configuration constants
├── database/
│   ├── DatabaseConnection.java   # Thread-safe JDBC Connection Pool
│   └── DatabaseInitializer.java  # Metadata & schema validation
├── model/                        # 17 Data Entities (Student, Drive, Resume, ATSResult, etc.)
├── dao/                          # 12 JDBC DAOs with PreparedStatement CRUD
├── service/                      # Business Services (Auth, Student, ATS, Eligibility, etc.)
├── ats/
│   ├── ATSScoreCategory.java     # Six weighted scoring categories
│   ├── ATSScoringEngine.java     # Deterministic ATS Scoring Algorithm
│   ├── EligibilityChecker.java   # Academic & Borderline Verification Engine
│   └── ResumeCoach.java          # Recommendations & Improvement Generator
├── resume/
│   ├── ResumeParser.java         # Strategy Parser Interface
│   ├── PDFResumeParser.java      # Apache PDFBox 3.x Parser
│   ├── DOCXResumeParser.java     # Apache POI 5.x Parser
│   ├── ResumeParserFactory.java  # Factory selector
│   └── ResumeTextNormalizer.java # Text cleaning, tokenization & n-grams
├── analytics/
│   └── ChartGenerator.java       # JFreeChart charts for placement KPIs
├── security/
│   ├── PasswordHasher.java       # BCrypt password hashing & salts
│   └── SessionManager.java       # Role-based singleton session manager
├── util/                         # DateUtil, FileUtil, UIUtil, ValidationUtil, CSVExporter
└── view/
    ├── LoginView.java            # Modern Login & Student Registration UI
    ├── StudentDashboardView.java # 10-module Student Dashboard
    ├── AdminDashboardView.java   # 10-module Administrator Dashboard
    ├── MainFrame.java            # Root Window Container & Navigation
    └── components/               # Custom UI Cards, Badges & Gauges
```

---

## 🧪 Automated Testing

PlaceWise includes automated JUnit 5 tests covering all core business logic, security boundaries, and authorization rules:
- **`ATSScoringEngineTest`**: Verifies category weights sum to 100%, validates deterministic scoring, and tests keyword detection.
- **`EligibilityCheckerTest`**: Validates boundary conditions:
  - ATS score 69 with borderline 70: **FAIL**
  - ATS score 70 with borderline 70: **PASS**
  - ATS score 85 with borderline 70: **PASS**
  - Academic checks: CGPA deficit, active backlogs, branch mismatches.
- **`ResumeTextNormalizerTest`**: Tests punctuation preservation for languages (C++, C#, Node.js), n-gram phrase extraction, and section detection.
- **`PasswordHasherTest`**: Validates unique BCrypt salts and password verification.
- **`SessionManagerTest`**: Enforces strict role isolation (students cannot access admin functions).
- **`SecurityAndAuthorizationTest`**: Verifies enterprise security controls:
  - Students cannot tamper with CGPA, backlogs, branch, or registration numbers.
  - Students are forbidden from invoking administrative service methods (`AuthorizationException`).
  - Brute-force account lockout activates after 5 failed login attempts for 5 minutes.
  - Registration role enforcement strictly assigns the `STUDENT` role.
  - Password change requires current password validation via BCrypt.
  - Server-side eligibility re-check upon application submission.

Run tests with:
```bash
mvn test
```
All **23 tests** execute with **100% pass rate**.

---

## 📄 License & Attribution

Designed and developed for university academic evaluation in **Programming in Java** at **Chitkara University**. All rights reserved.
