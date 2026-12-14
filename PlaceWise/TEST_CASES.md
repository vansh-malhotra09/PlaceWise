# PlaceWise Test Suite & Verification Matrix

## 1. Test Strategy Overview

The PlaceWise testing architecture encompasses automated **JUnit 5 unit tests**, **boundary value analyses**, **role-based security verifications**, and **UI functional walkthroughs**.

All automated tests are executed via Apache Maven Surefire:
```bash
mvn test
```

---

## 2. Automated JUnit 5 Test Case Catalog

| Test ID | Test Class | Test Name | Inputs | Expected Outcome | Result |
|---|---|---|---|---|---|
| **TC-01** | `ATSScoringEngineTest` | Category weights sum to 100% | `ATSScoreCategory.values()` | Sum of all pillar weights == 100 | **PASS** |
| **TC-02** | `ATSScoringEngineTest` | Boundary score 69 with borderline 70 | Resume scoring 69, Borderline = 70 | Marked as Ineligible (`isEligible() == false`) | **PASS** |
| **TC-03** | `ATSScoringEngineTest` | Boundary score 70 with borderline 70 | Resume scoring 70, Borderline = 70 | Marked as Eligible (`isEligible() == true`) | **PASS** |
| **TC-04** | `ATSScoringEngineTest` | High score 85 with borderline 70 | Comprehensive resume scoring > 80 | Marked as Eligible (`isEligible() == true`) | **PASS** |
| **TC-05** | `ATSScoringEngineTest` | Empty or null resume test | Empty string `""` | Score == 0, `isEligible() == false` | **PASS** |
| **TC-06** | `EligibilityCheckerTest` | Score 69 fails with borderline 70 | Score 69, Borderline 70 | Ineligible, ATS passed == false | **PASS** |
| **TC-07** | `EligibilityCheckerTest` | Score 70 passes with borderline 70 | Score 70, Borderline 70 | Eligible, ATS passed == true | **PASS** |
| **TC-08** | `EligibilityCheckerTest` | Score 85 passes with borderline 70 | Score 85, Borderline 70 | Eligible, ATS passed == true | **PASS** |
| **TC-09** | `EligibilityCheckerTest` | Low CGPA academic rejection | Student CGPA 7.2 vs Drive Min 7.5 | Ineligible, reason cites CGPA | **PASS** |
| **TC-10** | `EligibilityCheckerTest` | Active backlogs academic rejection | Student backlogs 1 vs Drive Max 0 | Ineligible, reason cites backlogs | **PASS** |
| **TC-11** | `EligibilityCheckerTest` | Ineligible branch rejection | Student ME branch vs Drive "CSE, IT" | Ineligible, reason cites branch | **PASS** |
| **TC-12** | `ResumeTextNormalizerTest` | Programming character preservation | `"C++, C#, Node.js, CI/CD"` | Punctuation preserved in tokens | **PASS** |
| **TC-13** | `ResumeTextNormalizerTest` | N-gram multi-word phrase extraction | `"Machine learning and AI"` | Bigrams contains `"machine learning"` | **PASS** |
| **TC-14** | `ResumeTextNormalizerTest` | Section detection segmentation | Text with Education, Projects, Skills | Identifies 3 distinct section blocks | **PASS** |
| **TC-15** | `PasswordHasherTest` | BCrypt salted hashing & verification | `"student123Secure!"` | Unique salts, match == true, wrong pass == false | **PASS** |
| **TC-16** | `SessionManagerTest` | Student role isolation | Login with Student role | `isStudent() == true`, `isAdmin() == false` | **PASS** |
| **TC-17** | `SessionManagerTest` | Admin role authorization | Login with Admin role | `isAdmin() == true`, `isStudent() == false` | **PASS** |
| **TC-18** | `SecurityAndAuthorizationTest` | Student profile update cannot alter CGPA | Student attempts to change CGPA from 8.85 to 9.99 | Academic fields ignored; CGPA remains 8.85 | **PASS** |
| **TC-19** | `SecurityAndAuthorizationTest` | Service-layer RBAC throws AuthorizationException | Student session calls `AdminService.getSystemSettings()` | Throws `AuthorizationException` | **PASS** |
| **TC-20** | `SecurityAndAuthorizationTest` | Brute force lockout after 5 failed logins | 5 invalid passwords for student email | Account locked for 5 minutes; 6th attempt rejected | **PASS** |
| **TC-21** | `SecurityAndAuthorizationTest` | Registration strictly assigns STUDENT role | User registers via `AuthService.register()` | `user.getRole() == Role.STUDENT` | **PASS** |
| **TC-22** | `SecurityAndAuthorizationTest` | Old password required to change password | Wrong current password provided to `changePassword()` | Throws `AuthenticationException` | **PASS** |
| **TC-23** | `SecurityAndAuthorizationTest` | Server-side eligibility re-check on application | Ineligible student invokes `ApplicationService.apply()` | Throws `ValidationException` rejecting application | **PASS** |

---

## 3. Boundary & Security Verification Details

### 3.1 ATS Score Boundary Verification
- **Score 69 (Borderline 70):** Candidate achieves 69.4 round to 69. The rule `score >= borderline` evaluates to `69 >= 70 = FALSE`. Result: ATS Screening Rejected.
- **Score 70 (Borderline 70):** Candidate achieves exactly 70.0. The rule `score >= borderline` evaluates to `70 >= 70 = TRUE`. Result: ATS Screening Approved.
- **Score 85 (Borderline 70):** Candidate achieves 85.0. Result: ATS Screening Approved.

### 3.2 Service-Layer Role-Based Access Control (RBAC)
- Rather than merely disabling or hiding UI buttons, all administrative operations (`AdminService`, `CompanyService.saveCompany`, `PlacementDriveService.saveDrive`, `ATSService.setConfiguredBorderline`, `NotificationService.broadcast`, `CSVExporter.exportStudentsToCSV`) check `SessionManager.isAdmin()` and throw an explicit `AuthorizationException` if invoked by an unauthorized session.

### 3.3 Academic Data Immutability for Students
- Students cannot modify their CGPA, active backlogs, engineering branch, graduation year, or university registration number through the UI or service layer (`StudentService.updateProfile`).
- Academic credentials may only be altered by authorized placement staff via `StudentService.adminUpdateStudent()`.

### 3.4 Brute-Force Defense & Credential Safety
- Failed authentication attempts increment a per-account counter. Reaching 5 consecutive failures triggers an automatic 5-minute lockout window.
- Error messages on login are uniformly generic ("Invalid email or password") to prevent user enumeration.
- Password input uses `JPasswordField` and `char[]` arrays which are zero-filled immediately following authentication to prevent credential retention in heap memory.

---

## 4. UI Functional Verification Checklist

- [x] **Login Page:** Sign-in functions for both Student (`aman.sharma@chitkara.edu.in`) and Admin (`admin@placewise.com`).
- [x] **Theme Switcher:** Instant runtime switching between FlatLightLaf and FlatDarkLaf across all views, dialogs, charts, and tables with preference persistence.
- [x] **Quick-Fill Demo:** Student and Admin demo credentials buttons placed conveniently beneath the Sign In button.
- [x] **Registration:** New student accounts validate email format, password complexity (>= 8 chars with letter + digit), password confirmation, and assign the `STUDENT` role.
- [x] **Profile Modification:** Contact details, skills, projects, and certifications update cleanly; academic metrics (CGPA, backlogs, branch, grad year) are strictly read-only.
- [x] **PDF/DOCX Extraction:** Apache PDFBox and Apache POI parse multi-line resumes asynchronously in a `SwingWorker` with visual status indicators.
- [x] **ATS Analysis:** Background thread computes deterministic scores across 6 categories without freezing the EDT, rendering scores in a circular gauge.
- [x] **Resume Coach:** Recommendations generate by category with interactive checkboxes and re-analysis capabilities.
- [x] **Eligible Companies:** Displays eligible drives matching academic and ATS cutoffs, submitting verified applications with server-side re-checks.
- [x] **Application Tracking:** Displays applied drives, status badges (APPLIED, SHORTLISTED, INTERVIEW_SCHEDULED, SELECTED, REJECTED), and interview dates.
- [x] **Admin Student Edit:** Dialog allows administrators to update student academic metrics (CGPA, backlogs, branch, grad year).
- [x] **Admin ATS Reports:** Comprehensive report table populated from ATS results with search filtering by student name, company, or status.
- [x] **Broadcast Announcements:** Multi-line text area with word wrapping sends placement notifications to student accounts.
- [x] **CSV Export:** Admin candidate records export to CSV with role verification and custom destination selection.
- [x] **Session Timeout:** Inactivity tracking automatically logs out idle users after 15 minutes.
