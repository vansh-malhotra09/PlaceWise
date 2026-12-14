package com.placewise.service;

import com.placewise.model.*;
import com.placewise.security.PasswordHasher;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * High-fidelity in-memory seed repository populated with realistic sample data.
 * Used automatically as a seamless fallback if the local MySQL 8.x service is offline,
 * ensuring the application can be evaluated or demonstrated anywhere without setup friction.
 *
 * <p>All dates are updated to 2026. Aman Sharma (student 1) has:
 * <ul>
 *   <li>A seed resume so "Resume Upload" shows a file</li>
 *   <li>An ATS result of 78/100 for Google India so the Overview card is correct</li>
 *   <li>3 applications matching his My Applications count</li>
 * </ul>
 * </p>
 */
public class MockDataStore {

    private static MockDataStore instance;

    public final Map<Integer, User>             users        = new ConcurrentHashMap<>();
    public final Map<Integer, Student>          students     = new ConcurrentHashMap<>();
    public final Map<Integer, Company>          companies    = new ConcurrentHashMap<>();
    public final Map<Integer, PlacementDrive>   drives       = new ConcurrentHashMap<>();
    public final Map<Integer, Resume>           resumes      = new ConcurrentHashMap<>();
    public final Map<Integer, ATSResult>        atsResults   = new ConcurrentHashMap<>();
    public final Map<Integer, Application>      applications = new ConcurrentHashMap<>();
    public final Map<Integer, Notification>     notifications = new ConcurrentHashMap<>();
    public final Map<Integer, ResumeSuggestion> suggestions  = new ConcurrentHashMap<>();
    public final Map<String, String>            adminSettings = new ConcurrentHashMap<>();

    private final AtomicInteger userSeq    = new AtomicInteger(100);
    private final AtomicInteger studentSeq = new AtomicInteger(100);
    private final AtomicInteger resumeSeq  = new AtomicInteger(100);
    private final AtomicInteger atsSeq     = new AtomicInteger(100);
    private final AtomicInteger appSeq     = new AtomicInteger(100);
    private final AtomicInteger notifSeq   = new AtomicInteger(100);
    private final AtomicInteger suggSeq    = new AtomicInteger(100);
    private final AtomicInteger driveSeq   = new AtomicInteger(100);
    private final AtomicInteger compSeq    = new AtomicInteger(100);

    private MockDataStore() {
        seedInitialData();
    }

    public static synchronized MockDataStore getInstance() {
        if (instance == null) {
            instance = new MockDataStore();
        }
        return instance;
    }

    // ─── Seed Data ───────────────────────────────────────────────────────────────

    private void seedInitialData() {
        // Admin Settings
        adminSettings.put("ats.default.borderline",         "70");
        adminSettings.put("system.registration.enabled",    "true");
        adminSettings.put("system.institution.name",        "Chitkara University");

        // ── 1. Admin Users ──────────────────────────────────────────────────────
        User admin1 = new User("admin@placewise.com", PasswordHasher.hashPassword("admin123"), Role.ADMIN);
        admin1.setId(1);
        users.put(1, admin1);

        User admin2 = new User("placement.head@chitkara.edu.in", PasswordHasher.hashPassword("admin123"), Role.ADMIN);
        admin2.setId(2);
        users.put(2, admin2);

        // ── 2. Companies ────────────────────────────────────────────────────────
        createCompany(1, "Google India",           "Technology & Cloud",       "https://google.com/careers",    "World's leading search and cloud services company.",            "Bengaluru, Karnataka");
        createCompany(2, "Microsoft IDC",          "Enterprise Software",       "https://careers.microsoft.com", "Global leader in software, cloud computing and hardware.",      "Hyderabad, Telangana");
        createCompany(3, "Amazon Web Services",    "E-Commerce & Cloud",        "https://amazon.jobs",           "Customer-centric multinational technology pioneer.",            "Gurugram, Haryana");
        createCompany(4, "Tata Consultancy Services", "IT & Consulting",        "https://tcs.com/careers",       "Leading global IT services and business solutions company.",    "Noida, Uttar Pradesh");
        createCompany(5, "Infosys",                "IT Services",               "https://infosys.com/careers",   "Global leader in next-generation digital services.",           "Chandigarh, India");
        createCompany(6, "Deloitte USI",           "Consulting & Advisory",     "https://deloitte.com",          "Premier management consulting, audit, and tax services firm.", "Bengaluru, Karnataka");
        createCompany(7, "Flipkart",               "E-Commerce",                "https://flipkartcareers.com",   "India's homegrown e-commerce powerhouse.",                     "Bengaluru, Karnataka");
        createCompany(8, "Wipro Technologies",     "IT Consulting",             "https://careers.wipro.com",     "Global information technology and business consulting firm.",  "Pune, Maharashtra");

        // ── 3. Placement Drives (all graduation year 2026, deadlines in future) ─
        createDrive(1, 1, "Google India", "Software Development Engineer (SDE-1)",
                "Develop high-scale distributed backend systems and cloud APIs. Mandatory: Java, Algorithms, Data Structures, System Design, REST API, Cloud Computing, Microservices, Git.",
                28.5, "Bengaluru, Karnataka", 8.0, 0, "CSE, IT", 2026, 75,
                List.of("Java","Data Structures","Algorithms","System Design","REST API","Microservices","Git","Cloud Computing"),
                List.of("algorithms","microservices","distributed systems","concurrency","rest api","unit testing","git","cloud"));

        createDrive(2, 2, "Microsoft IDC", "Full Stack Software Engineer",
                "Build modern cloud-native web platforms using React, TypeScript, Java/C#, Azure, Docker, REST APIs, and SQL.",
                24.0, "Hyderabad, Telangana", 7.5, 0, "CSE, IT, ECE", 2026, 70,
                List.of("Java","React","TypeScript","SQL","Docker","REST API","Azure","Git"),
                List.of("react","typescript","full stack","docker","azure","sql","rest api","unit testing"));

        createDrive(3, 3, "Amazon Web Services", "Cloud Support & DevOps Engineer",
                "Architect and support enterprise cloud infrastructure on AWS. Strong expertise in Linux, Docker, Kubernetes, Python/Java, CI/CD, Networking.",
                22.0, "Gurugram, Haryana", 7.0, 0, "CSE, IT, ECE, EE", 2026, 70,
                List.of("AWS","Linux","Docker","Kubernetes","Python","Java","CI/CD","Git"),
                List.of("aws","cloud","linux","docker","kubernetes","devops","ci/cd","networking"));

        createDrive(4, 4, "Tata Consultancy Services", "Systems Engineer (Digital)",
                "Entry-level engineering role for core enterprise application development. Requires strong fundamentals in Java or Python, SQL, and problem solving.",
                7.0, "Noida, Uttar Pradesh", 6.5, 1, "ALL", 2026, 60,
                List.of("Java","SQL","Data Structures","HTML/CSS","Git"),
                List.of("java","sql","oop","database","problem solving","git"));

        createDrive(5, 5, "Infosys", "Java Backend Developer (Specialist)",
                "Build robust enterprise backends using Spring Boot, Hibernate, MySQL, and REST APIs. Strong knowledge of Java 17+, Maven, and JUnit.",
                9.5, "Chandigarh, India", 6.8, 0, "CSE, IT", 2026, 65,
                List.of("Java","Spring Boot","SQL","MySQL","REST API","Maven","JUnit"),
                List.of("spring boot","java","hibernate","rest api","mysql","maven","junit"));

        createDrive(6, 6, "Deloitte USI", "Technology Consultant",
                "Consulting role bridging business requirements and cloud platforms. Requires strong communication, data analysis (SQL, Python, Excel), and cloud fundamentals.",
                11.0, "Bengaluru, Karnataka", 7.0, 0, "CSE, IT, ECE", 2026, 65,
                List.of("SQL","Python","Data Analysis","Cloud Computing","Excel"),
                List.of("data analysis","sql","cloud","consulting","python","communication"));

        createDrive(7, 7, "Flipkart", "Backend Engineer (Supply Chain)",
                "Architect high-throughput supply chain event pipelines using Java, Kafka, Spring Boot, MySQL, Redis, and Docker.",
                18.0, "Bengaluru, Karnataka", 7.5, 0, "CSE, IT", 2026, 70,
                List.of("Java","Spring Boot","MySQL","Redis","Kafka","Docker","REST API"),
                List.of("kafka","redis","spring boot","java","scalability","docker","rest api"));

        createDrive(8, 8, "Wipro Technologies", "Project Engineer",
                "Software engineering graduate training program covering full lifecycle application development.",
                5.5, "Pune, Maharashtra", 6.0, 2, "ALL", 2026, 55,
                List.of("Java","SQL","HTML/CSS","Git"),
                List.of("java","sql","html","css","git","teamwork"));

        // ── 4. Sample Students ──────────────────────────────────────────────────
        // Student 1: High Achiever (graduation year updated to 2026)
        createStudentProfile(11, "aman.sharma@chitkara.edu.in", "student123", "Aman Sharma", "2110990011",
                "+91 9876543210", "CSE", 2026, 8.85, 0,
                "Java, Spring Boot, Python, SQL, MySQL, Docker, Kubernetes, AWS, Git, REST API, Data Structures, Algorithms",
                "Smart Placement Portal: Engineered full-stack Java platform with Spring Boot and MySQL serving 1000+ users. Cloud Resume Matcher: Microservice running Docker on AWS ECS.",
                "Oracle Certified Associate: Java SE 8 Programmer, AWS Certified Cloud Practitioner");

        // Student 2: Top Scorer
        createStudentProfile(12, "priya.verma@chitkara.edu.in", "student123", "Priya Verma", "2110990022",
                "+91 9876543211", "CSE", 2026, 9.20, 0,
                "Java, React, TypeScript, Spring Boot, Docker, SQL, MongoDB, Git, REST API, System Design",
                "Enterprise Resource Planner: React & Spring Boot application with 99.5% uptime. Algorithmic Trading Bot: Real-time latency optimization under 2ms.",
                "AWS Certified Solutions Architect, HackerRank Java 5-Star");

        // Student 3: Moderate Student
        createStudentProfile(13, "rahul.gupta@chitkara.edu.in", "student123", "Rahul Gupta", "2110990033",
                "+91 9876543212", "IT", 2026, 7.45, 0,
                "Java, SQL, MySQL, HTML, CSS, JavaScript, Git, REST API",
                "Library Management System: Built in Core Java and JDBC. Portfolio Website: Responsive web design.",
                "Coursera Full Stack Web Development Specialization");

        // Student 4: Backlog Student (Demonstrates Academic Ineligibility)
        createStudentProfile(14, "rohan.mehra@chitkara.edu.in", "student123", "Rohan Mehra", "2110990044",
                "+91 9876543213", "ME", 2026, 6.20, 2,
                "Python, SQL, AutoCAD, SolidWorks",
                "Robotic Arm Simulation: MATLAB and Python control software.",
                "AutoCAD Professional Certified");

        // Student 5: ECE Student
        createStudentProfile(15, "ananya.singh@chitkara.edu.in", "student123", "Ananya Singh", "2110990055",
                "+91 9876543214", "ECE", 2026, 8.10, 0,
                "Python, C++, Linux, Docker, Git, Machine Learning, AWS",
                "IoT Smart Home Automation: Raspberry Pi & AWS IoT Core. Embedded Gesture Recognition: OpenCV & C++.",
                "AWS Certified Developer Associate");

        // ── 5. Resume for Aman Sharma (student ID = 1) ─────────────────────────
        Resume amanResume = new Resume();
        amanResume.setId(1);
        amanResume.setStudentId(1);  // student ID = userId - 10 = 11 - 10 = 1
        amanResume.setFileName("Aman_Sharma_Resume.pdf");
        amanResume.setFileType(Resume.FileType.PDF);
        amanResume.setVersion(1);
        amanResume.setExtractedText(
            "Aman Sharma | aman.sharma@chitkara.edu.in | +91 9876543210\n" +
            "B.Tech Computer Science | Chitkara University | CGPA: 8.85 | 2026\n\n" +
            "TECHNICAL SKILLS\n" +
            "Java, Spring Boot, Python, SQL, MySQL, Docker, Kubernetes, AWS, Git, REST API, Data Structures, Algorithms, Microservices\n\n" +
            "PROJECTS\n" +
            "Smart Placement Portal: Engineered full-stack Java platform with Spring Boot and MySQL serving 1000+ users.\n" +
            "Cloud Resume Matcher: Microservice running Docker on AWS ECS with real-time ATS scoring.\n\n" +
            "CERTIFICATIONS\n" +
            "Oracle Certified Associate: Java SE 8 Programmer\n" +
            "AWS Certified Cloud Practitioner\n"
        );
        amanResume.setUploadedAt(LocalDateTime.now().minusDays(10));
        resumes.put(1, amanResume);

        // ── 6. ATS Result for Aman Sharma (drive 1 = Google India, score 78/100) ─
        ATSResult amanATS = new ATSResult();
        amanATS.setId(1);
        amanATS.setStudentId(1);
        amanATS.setDriveId(1);
        amanATS.setResumeId(1);
        amanATS.setOverallScore(78);
        amanATS.setBorderlineUsed(75);
        amanATS.setEligible(true);
        amanATS.setSkillsScore(82);
        amanATS.setKeywordsScore(76);
        amanATS.setProjectsScore(70);
        amanATS.setEducationScore(90);
        amanATS.setCertificationsScore(80);
        amanATS.setCompletenessScore(75);
        amanATS.setMatchedKeywords(Arrays.asList("java","data structures","algorithms","rest api","git","cloud","microservices"));
        amanATS.setMissingKeywords(Arrays.asList("unit testing","concurrency","distributed systems"));
        amanATS.setCompanyName("Google India");
        amanATS.setJobRole("Software Development Engineer (SDE-1)");
        amanATS.setAnalyzedAt(LocalDateTime.now().minusDays(8));
        atsResults.put(1, amanATS);

        // ATS Result for drive 2 (Microsoft) for Aman
        ATSResult amanATS2 = new ATSResult();
        amanATS2.setId(2);
        amanATS2.setStudentId(1);
        amanATS2.setDriveId(2);
        amanATS2.setResumeId(1);
        amanATS2.setOverallScore(72);
        amanATS2.setBorderlineUsed(70);
        amanATS2.setEligible(true);
        amanATS2.setSkillsScore(74);
        amanATS2.setKeywordsScore(68);
        amanATS2.setProjectsScore(72);
        amanATS2.setEducationScore(85);
        amanATS2.setCertificationsScore(70);
        amanATS2.setCompletenessScore(75);
        amanATS2.setMatchedKeywords(Arrays.asList("java","sql","rest api","git","docker"));
        amanATS2.setMissingKeywords(Arrays.asList("react","typescript","azure"));
        amanATS2.setCompanyName("Microsoft IDC");
        amanATS2.setJobRole("Full Stack Software Engineer");
        amanATS2.setAnalyzedAt(LocalDateTime.now().minusDays(7));
        atsResults.put(2, amanATS2);

        // ATS Result for Infosys (drive 5) for Aman
        ATSResult amanATS3 = new ATSResult();
        amanATS3.setId(3);
        amanATS3.setStudentId(1);
        amanATS3.setDriveId(5);
        amanATS3.setResumeId(1);
        amanATS3.setOverallScore(83);
        amanATS3.setBorderlineUsed(65);
        amanATS3.setEligible(true);
        amanATS3.setSkillsScore(88);
        amanATS3.setKeywordsScore(80);
        amanATS3.setProjectsScore(76);
        amanATS3.setEducationScore(90);
        amanATS3.setCertificationsScore(85);
        amanATS3.setCompletenessScore(80);
        amanATS3.setMatchedKeywords(Arrays.asList("java","spring boot","sql","rest api","maven","mysql"));
        amanATS3.setMissingKeywords(Arrays.asList("junit","hibernate"));
        amanATS3.setCompanyName("Infosys");
        amanATS3.setJobRole("Java Backend Developer (Specialist)");
        amanATS3.setAnalyzedAt(LocalDateTime.now().minusDays(6));
        atsResults.put(3, amanATS3);

        // Resume suggestions for Aman's ATS analyses (seeded for results 3, 2, and 1)
        // Suggestions for result 3 (Infosys - 83/100, latest)
        createSuggestion(3, ResumeSuggestion.SuggestionCategory.SKILLS, ResumeSuggestion.Priority.HIGH,
                "Add 'Spring Cloud' and 'Microservices' architecture experience to highlight distributed backend skills.");
        createSuggestion(3, ResumeSuggestion.SuggestionCategory.PROJECTS, ResumeSuggestion.Priority.MEDIUM,
                "Quantify benchmarks in Smart Placement Portal (e.g. 'Handled 500+ req/sec with sub-50ms latency').");
        createSuggestion(3, ResumeSuggestion.SuggestionCategory.SKILLS, ResumeSuggestion.Priority.HIGH,
                "Incorporate automated unit testing keywords: 'JUnit 5', 'Mockito', and 'Test-Driven Development (TDD)'.");
        createSuggestion(3, ResumeSuggestion.SuggestionCategory.CERTIFICATIONS, ResumeSuggestion.Priority.MEDIUM,
                "Showcase 'Oracle Certified Associate: Java SE 8' prominently under a dedicated Certifications section.");
        createSuggestion(3, ResumeSuggestion.SuggestionCategory.FORMATTING, ResumeSuggestion.Priority.LOW,
                "Maintain uniform bullet spacing and strong action verbs (Engineered, Architected, Optimized) across all project bullets.");

        // Suggestions for result 2 (Microsoft IDC - 72/100)
        createSuggestion(2, ResumeSuggestion.SuggestionCategory.SKILLS, ResumeSuggestion.Priority.HIGH,
                "Include TypeScript and React in your skills to match full-stack requirements.");
        createSuggestion(2, ResumeSuggestion.SuggestionCategory.SKILLS, ResumeSuggestion.Priority.HIGH,
                "Add Azure Cloud experience (Azure App Service, Azure SQL) alongside AWS.");
        createSuggestion(2, ResumeSuggestion.SuggestionCategory.PROJECTS, ResumeSuggestion.Priority.MEDIUM,
                "Feature a full-stack project demonstrating end-to-end CI/CD automation with GitHub Actions.");

        // Suggestions for result 1 (Google India - 78/100)
        createSuggestion(1, ResumeSuggestion.SuggestionCategory.SKILLS, ResumeSuggestion.Priority.HIGH,
                "Add 'concurrent programming' and 'distributed systems' keywords to your resume.");
        createSuggestion(1, ResumeSuggestion.SuggestionCategory.SKILLS, ResumeSuggestion.Priority.HIGH,
                "Include JUnit 5 or Mockito in your skills — it is mandatory for SDE-1 roles.");
        createSuggestion(1, ResumeSuggestion.SuggestionCategory.PROJECTS, ResumeSuggestion.Priority.MEDIUM,
                "Add quantifiable metrics to Cloud Resume Matcher project (e.g., '50ms p99 latency').");
        createSuggestion(1, ResumeSuggestion.SuggestionCategory.SKILLS, ResumeSuggestion.Priority.MEDIUM,
                "Use the term 'concurrency' (not just 'multithreading') in project descriptions.");

        // ── 7. Sample Applications for Aman Sharma (3 total — matches Overview) ─
        // App 1: Google India — SHORTLISTED (ATS result 1)
        createApplication(1, 1, 1, 1, Application.ApplicationStatus.SHORTLISTED,
                "Candidate shortlisted for technical round 1.");

        // App 2: Microsoft IDC — INTERVIEW_SCHEDULED (updated date to 2026)
        createApplication(2, 1, 2, 2, Application.ApplicationStatus.INTERVIEW_SCHEDULED,
                "Interview scheduled on Jan 15, 2026 at 11:00 AM.");

        // App 3: Infosys — SELECTED
        createApplication(3, 1, 5, 3, Application.ApplicationStatus.SELECTED,
                "Selected! CTC 9.5 LPA. Offer letter dispatched.");

        // Apps for other students
        createApplication(4, 2, 1, 4, Application.ApplicationStatus.SELECTED,
                "Selected! SDE-1 Offer extended at 28.5 LPA.");
        createApplication(5, 3, 4, 5, Application.ApplicationStatus.APPLIED,
                "Application under review.");

        // ── 8. Notifications (dates updated to 2026) ────────────────────────────
        createNotification(11, "Application Shortlisted!",
                "Congratulations! Google India has shortlisted your profile for SDE-1.",
                Notification.NotificationType.APPLICATION_UPDATE);

        createNotification(11, "Interview Scheduled",
                "Microsoft IDC technical interview scheduled for Jan 15, 2026 at 11:00 AM.",
                Notification.NotificationType.INFO);

        createNotification(11, "Application Selected - Infosys!",
                "Congratulations! You have been selected by Infosys for Java Backend Developer at 9.5 LPA.",
                Notification.NotificationType.APPLICATION_UPDATE);

        createNotification(11, "New Placement Drive",
                "Flipkart has announced a new placement drive for Backend Engineer at 18 LPA. Deadline: 30 days.",
                Notification.NotificationType.DRIVE_ANNOUNCEMENT);
    }

    // ─── Factory Helpers ─────────────────────────────────────────────────────────

    private Company createCompany(int id, String name, String industry, String web, String desc, String hq) {
        Company c = new Company();
        c.setId(id);
        c.setName(name);
        c.setIndustry(industry);
        c.setWebsite(web);
        c.setDescription(desc);
        c.setHeadquarters(hq);
        c.setActive(true);
        c.setCreatedAt(LocalDateTime.now().minusDays(30));
        companies.put(id, c);
        return c;
    }

    private void createDrive(int id, int compId, String compName, String role, String desc, double lpa,
                             String loc, double cgpa, int backlogs, String branches, int gradYear, int atsMin,
                             List<String> skills, List<String> keywords) {
        PlacementDrive d = new PlacementDrive();
        d.setId(id);
        d.setCompanyId(compId);
        d.setCompanyName(compName);
        d.setJobRole(role);
        d.setJobDescription(desc);
        d.setPackageLpa(lpa);
        d.setJobLocation(loc);
        d.setMinCgpa(cgpa);
        d.setMaxBacklogs(backlogs);
        d.setEligibleBranches(branches);
        d.setGraduationYear(gradYear);
        d.setAtsMinScore(atsMin);
        d.setApplicationDeadline(LocalDateTime.now().plusDays(45));  // 45 days in future
        d.setMaxPositions(10);
        d.setActive(true);
        d.setStatus(DriveStatus.UPCOMING);
        d.setRequiredSkills(skills);
        d.setRequiredKeywords(keywords);
        d.setCreatedAt(LocalDateTime.now().minusDays(10));
        drives.put(id, d);
    }

    private void createStudentProfile(int userId, String email, String pass, String name, String regNo,
                                      String phone, String branch, int gradYear, double cgpa, int backlogs,
                                      String skillsText, String projectsText, String certsText) {
        User u = new User(email, PasswordHasher.hashPassword(pass), Role.STUDENT);
        u.setId(userId);
        users.put(userId, u);

        int studentId = userId - 10;  // e.g. userId=11 → studentId=1
        Student s = new Student();
        s.setId(studentId);
        s.setUserId(userId);
        s.setEmail(email);
        s.setFullName(name);
        s.setRegistrationNumber(regNo);
        s.setPhone(phone);
        s.setUniversity("Chitkara University");
        s.setBranch(branch);
        s.setGraduationYear(gradYear);
        s.setCgpa(cgpa);
        s.setActiveBacklogs(backlogs);
        s.setTechnicalSkills(skillsText);
        s.setProjects(projectsText);
        s.setCertifications(certsText);
        s.calculateProfileCompletion();
        s.setCreatedAt(LocalDateTime.now().minusDays(20));
        students.put(studentId, s);
    }

    private void createApplication(int id, int studentId, int driveId, int atsResultId,
                                   Application.ApplicationStatus status, String remarks) {
        Application a = new Application();
        a.setId(id);
        a.setStudentId(studentId);
        a.setDriveId(driveId);
        a.setAtsResultId(atsResultId);
        a.setStatus(status);
        a.setRemarks(remarks);
        a.setAppliedAt(LocalDateTime.now().minusDays(5));

        Student s = students.get(studentId);
        if (s != null) a.setStudentName(s.getFullName());

        PlacementDrive d = drives.get(driveId);
        if (d != null) {
            a.setCompanyName(d.getCompanyName());
            a.setJobRole(d.getJobRole());
            a.setPackageLpa(d.getPackageLpa());
        }

        // Look up the ATS score for display
        ATSResult ar = atsResults.get(atsResultId);
        if (ar != null) a.setAtsScore(ar.getOverallScore());

        applications.put(id, a);
    }

    private void createNotification(int userId, String title, String msg, Notification.NotificationType type) {
        int id = notifSeq.incrementAndGet();
        Notification n = new Notification(userId, title, msg, type);
        n.setId(id);
        notifications.put(id, n);
    }

    private void createSuggestion(int atsResultId, ResumeSuggestion.SuggestionCategory category,
                                 ResumeSuggestion.Priority priority, String suggestion) {
        int id = suggSeq.incrementAndGet();
        ResumeSuggestion s = new ResumeSuggestion();
        s.setId(id);
        s.setAtsResultId(atsResultId);
        s.setStudentId(1);
        s.setCategory(category);
        s.setPriority(priority);
        s.setSuggestion(suggestion);
        s.setCompleted(false);
        suggestions.put(id, s);
    }

    // ─── Sequence Generators ─────────────────────────────────────────────────────
    public int nextUserId()    { return userSeq.incrementAndGet(); }
    public int nextStudentId() { return studentSeq.incrementAndGet(); }
    public int nextResumeId()  { return resumeSeq.incrementAndGet(); }
    public int nextAtsId()     { return atsSeq.incrementAndGet(); }
    public int nextAppId()     { return appSeq.incrementAndGet(); }
    public int nextNotifId()   { return notifSeq.incrementAndGet(); }
    public int nextSuggId()    { return suggSeq.incrementAndGet(); }
    public int nextDriveId()   { return driveSeq.incrementAndGet(); }
    public int nextCompId()    { return compSeq.incrementAndGet(); }
}
