# PlaceWise: Technical Viva Questions & Answers

*Prepared for University Evaluation in Programming in Java | Chitkara University*

---

### Q1: What is the high-level architecture of PlaceWise?
**Answer:** PlaceWise is architected using a **Layered Object-Oriented Architecture (Layered Architecture)** separated into five distinct responsibilities:
1. **Model Layer (`com.placewise.model`):** Encapsulated data entities matching relational database tables.
2. **Data Access Object Layer (`com.placewise.dao`):** Pure JDBC PreparedStatement operations for CRUD persistence.
3. **Service Layer (`com.placewise.service`):** Business logic, transaction orchestration, and data validation.
4. **Engine / Domain Layer (`com.placewise.ats`, `com.placewise.resume`):** Text extraction, normalization, ATS keyword scoring, and eligibility checks.
5. **View Layer (`com.placewise.view`):** Event Dispatch Thread (EDT) Java Swing screens styled with FlatLaf.

---

### Q2: Why did you choose FlatLaf over default Swing Look and Feel?
**Answer:** Default Swing look and feels (such as Metal or Windows Classic) use outdated rendering pipelines from the 1990s. **FlatLaf** is a modern, open-source Look and Feel that provides:
- Clean, flat, modern commercial design with rounded borders and modern paddings.
- HiDPI display scaling support for 4K / high-resolution laptop monitors.
- Native light and dark theme switching without breaking custom components.
- Modern font rendering and anti-aliasing hints.

---

### Q3: How is database connection pooling implemented in PlaceWise?
**Answer:** In `com.placewise.database.DatabaseConnection`, we implement a thread-safe connection pool using Java's `ArrayBlockingQueue<Connection>` and the **Singleton design pattern**. Instead of opening and closing expensive TCP connections for every database query, the pool maintains reusable open connections. When a DAO invokes `getConnection()`, a connection is polled from the queue. When the operation completes, `releaseConnection()` sanitizes `autoCommit` and returns the connection to the queue.

---

### Q4: Why is `PreparedStatement` preferred over `Statement`?
**Answer:**
1. **SQL Injection Prevention:** `PreparedStatement` uses parameterized placeholders (`?`), treating input strictly as literal values rather than executable SQL fragments.
2. **Pre-compilation & Performance:** The database parses, compiles, and optimizes the SQL execution plan once. Subsequent executions with different parameters reuse the cached query plan.
3. **Type Safety:** Handles proper conversion of Java types (`Timestamp`, `BigDecimal`, `Double`, `String`) to MySQL types automatically.

---

### Q5: How does the ATS resume analyzer extract text from PDF and DOCX files?
**Answer:** We implemented the **Strategy Pattern** via `ResumeParser`:
- For PDF files, **Apache PDFBox 3.x** (`org.apache.pdfbox.Loader`) loads the binary document and uses `PDFTextStripper` to extract structured text based on glyph positions.
- For DOCX files, **Apache POI 5.x** (`org.apache.poi.xwpf.usermodel.XWPFDocument`) parses the OpenXML package and uses `XWPFWordExtractor` to extract paragraph text.
- `ResumeParserFactory` detects the file extension (`.pdf` or `.docx`) and dispatches to the correct parser polymorphically.

---

### Q6: Explain the ATS scoring model and its weights.
**Answer:** The scoring engine computes an objective score out of 100 based on six weighted categories:
1. **Technical Skills Matching (35%):** Normalized substring and token matching of candidate skills against company requirements.
2. **Required Keywords (25%):** Exact keyword phrase detection in the resume text.
3. **Relevant Projects (15%):** Action verbs, tech stack mentions, and quantifiable outcomes in the projects section.
4. **Education Requirements (10%):** Detection of degree (B.Tech, M.Tech), university name, branch, and CGPA references.
5. **Certifications (5%):** Recognition of vendor credentials (AWS, Oracle, Coursera, NPTEL).
6. **Resume Completeness (10%):** Contact info (email, phone), section structure, and appropriate word count (250–1200 words).

---

### Q7: What are the boundary conditions for ATS screening?
**Answer:**
- Default borderline: 70/100 (configurable globally or per placement drive).
- If ATS score is **69** and borderline is **70**, the candidate **fails** (`69 >= 70` is `false`).
- If ATS score is **70** and borderline is **70**, the candidate **passes** (`70 >= 70` is `true`).
- If ATS score is **85**, the candidate passes.
- A passing ATS score is necessary but not sufficient: the candidate must also satisfy all academic criteria (CGPA cutoff, max backlogs, eligible branches) before unlocking the "Eligible Companies" portal.

---

### Q8: How do you prevent the Swing UI from freezing during resume analysis?
**Answer:** Swing is single-threaded and executes UI events on the **Event Dispatch Thread (EDT)**. If heavy operations (file parsing, text normalization, database queries) are executed on the EDT, the interface becomes unresponsive. We use `SwingWorker<T, V>`, where:
- `doInBackground()` runs the parsing and ATS scoring algorithm on a separate worker thread from Java's background thread pool.
- `done()` executes on the EDT when the background computation finishes, safely updating the GUI labels, circular score gauge, and breakdown tables.

---

### Q9: Why did you use BCrypt for password hashing instead of SHA-256 or MD5?
**Answer:**
- MD5 and SHA-256 are fast cryptographic hash functions, making them vulnerable to brute-force attacks and rainbow table lookups using modern GPUs.
- **BCrypt** is an adaptive, slow key-derivation function based on the Blowfish cipher. It incorporates a per-password random **salt** (preventing rainbow table attacks) and a configurable **work factor / cost parameter** (10 rounds in PlaceWise) that requires substantial CPU time per hash, making brute-force dictionary attacks computationally infeasible.

---

### Q10: How are Java Collections used in PlaceWise?
**Answer:**
- **`ArrayList`:** Dynamic indexing and table data backing.
- **`TreeSet` with `String.CASE_INSENSITIVE_ORDER`:** Case-insensitive storage of technical skills and keyword dictionaries.
- **`LinkedHashMap`:** Preserves section detection order (Education $\rightarrow$ Projects $\rightarrow$ Skills) to evaluate resume structure.
- **`ConcurrentHashMap`:** Thread-safe in-memory cache and seed repository in `MockDataStore`.

---

### Q11: How is the Stream API used in PlaceWise?
**Answer:**
PlaceWise utilizes Java 8+ Streams and lambda expressions for:
- Filtering drives: `driveList.stream().filter(d -> d.getPackageLpa() >= minPkg && d.getMinCgpa() <= maxCgpa).collect(Collectors.toList())`
- Detecting skills: `COMMON_TECH_SKILLS.stream().filter(skill -> text.contains(skill)).collect(Collectors.toList())`
- Counting keyword occurrences and mapping entity properties.

---

### Q12: How do you prevent duplicate job applications?
**Answer:**
At the database level, the `applications` table enforces a unique compound constraint:
`UNIQUE KEY uk_student_drive (student_id, drive_id)`
At the application service level, `ApplicationService.apply()` checks `applicationDAO.existsByStudentAndDrive(studentId, driveId)` prior to insertion, throwing a `PlaceWiseException` if already submitted.

---

### Q13: What happens if MySQL is not running on the evaluator's laptop?
**Answer:** PlaceWise incorporates a graceful fallback architecture:
`DatabaseConnection.isAvailable()` checks whether the MySQL server is responding on localhost:3306. If MySQL is offline, the service layer transparently delegates to `MockDataStore`, which is initialized with the exact sample data from `03_insert_sample_data.sql`. This ensures zero crashes during demonstrations while preserving the full production JDBC code.

---

### Q14: How does runtime theme switching work with FlatLaf in PlaceWise?
**Answer:**
We architected a centralized singleton `ThemeManager` (`com.placewise.util.ThemeManager`):
1. **Dynamic LaF Application:** To switch themes, we invoke `FlatLightLaf.setup()` or `FlatDarkLaf.setup()`.
2. **Window Hierarchy Traversal:** We then call `FlatLaf.updateUI()`, which traverses all active displayable frames and dialogs via `SwingUtilities.updateComponentTreeUI()`, refreshing UI delegates on the Event Dispatch Thread (EDT).
3. **Preference Persistence:** The user's theme selection (`"LIGHT"` vs `"DARK"`) is stored in Java's native user preference repository using `java.util.prefs.Preferences.userNodeForPackage()`, ensuring the theme persists across application restarts.
4. **Theme Change Callbacks:** Components register listeners with `ThemeManager.addThemeChangeListener()`, allowing custom elements (such as `MetricCard`, `SidebarButton`, and `ChartGenerator`) to update their background and foreground colors dynamically.

---

### Q15: Why is role-based authorization enforced in the service layer rather than just hiding UI buttons?
**Answer:**
Enforcing security solely in the view/presentation layer is an antipattern known as "Security through Obscurity".
- If authorization checks only hide buttons or disable menu items, any flawed UI routing, memory manipulation, or programmatic call (such as a unit test or future integration) can bypass the check and execute restricted operations.
- In PlaceWise, **defense in depth** is enforced: every sensitive method across `AdminService`, `CompanyService`, `PlacementDriveService`, `ATSService`, and `NotificationService` verifies `SessionManager.isAdmin()` and throws an `AuthorizationException` if the current user lacks the `ADMIN` role.
- Furthermore, students can only query or operate on their own student ID, which is derived securely from the authenticated session (`SessionManager.getCurrentStudent()`) rather than trusting any ID passed from client components.

---

### Q16: Why are CGPA, active backlogs, branch, and graduation year strictly read-only for students?
**Answer:**
In campus placement systems, eligibility for high-tier company drives is governed by academic metrics (e.g., Google requires CGPA $\ge 8.0$ and 0 active backlogs).
- If students could edit their own CGPA or backlogs in their profile, they could artificially inflate their scores to make themselves eligible for high-paying drives.
- Therefore, `StudentService.updateProfile()` restricts student updates to self-reported personal fields: phone number, bio, skills, projects, certifications, and LinkedIn/GitHub links. Any attempt to pass modified academic fields is ignored.
- Academic parameters can only be altered by authorized university administrators through `StudentService.adminUpdateStudent()`, which requires `ADMIN` privileges.

---

### Q17: How is the brute-force account lockout mechanism implemented?
**Answer:**
To defend against automated password dictionary and brute-force attacks:
1. In `AuthService`, failed login attempts are tracked per email in a memory map with timestamp tracking.
2. If an account experiences **5 consecutive failed attempts**, `isLockedOut(email)` evaluates to `true`, and the account is locked for a duration of **5 minutes**.
3. All login failures return an identical, generic message: `"Invalid email or password. Please verify your credentials."` This prevents attacker enumeration of valid user emails.
4. When a user successfully authenticates, their failure counter is reset to 0.
5. In addition, `JPasswordField.getPassword()` yields a `char[]` rather than an immutable `java.lang.String`. As soon as authentication or hashing concludes, the character array is overwritten with zeros (`Arrays.fill(pwd, '0')`) to prevent sensitive plaintext passwords from persisting in heap memory.

---

### Q18: How is the central Theme Palette organized across PlaceWise?
**Answer:**
Rather than hardcoding arbitrary `Color` constants inside view components, all custom colors are governed centrally:
- `ThemeManager` defines a semantic palette: `getContentBackground()`, `getCardBackground()`, `getCardBorder()`, `getTextPrimary()`, `getTextSecondary()`, `getAccentColor()`, `getTableAlternateRowColor()`, and `getTableHeaderBackground()`.
- Each method inspects `isDarkMode()` to supply the correct high-contrast hex code for both Light and Dark modes.
- `UIUtil.styleTable()` applies consistent 36px row heights, zebra striping, selection highlights, and custom badge renderers for statuses (`SELECTED` green, `REJECTED` red, `SHORTLISTED/INTERVIEW` amber, `APPLIED` blue).
- In `ChartGenerator`, JFreeChart charts are styled with `themeAwareChart()`, configuring transparent chart backgrounds, theme-matching plot backgrounds, gridlines, axis labels, and utilizing `StandardBarPainter` to replace glossy gradients with clean flat bars.

---

### Q19: How does the automatic session timeout work?
**Answer:**
PlaceWise implements a 15-minute inactivity timeout to protect unattended workstations:
- `SessionManager` maintains a `lastActivityTime` timestamp and a background `javax.swing.Timer` that checks elapsed idle time every 60 seconds.
- In `MainFrame`, a global AWT event listener (`Toolkit.getDefaultToolkit().addAWTEventListener()`) monitors mouse movements, mouse clicks, and key presses across the application, invoking `SessionManager.updateActivity()` on user action.
- If no user interaction occurs for 15 minutes, `SessionManager.logout()` is triggered, clearing the session state, and the `onSessionExpired` callback notifies the `MainFrame` on the EDT to dispose of the dashboard and return to the `LoginView` with a warning message.
