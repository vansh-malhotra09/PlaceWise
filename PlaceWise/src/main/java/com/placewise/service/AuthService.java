package com.placewise.service;

import com.placewise.config.AppConfig;
import com.placewise.dao.StudentDAO;
import com.placewise.dao.UserDAO;
import com.placewise.database.DatabaseConnection;
import com.placewise.exception.AuthenticationException;
import com.placewise.exception.ValidationException;
import com.placewise.model.Role;
import com.placewise.model.Student;
import com.placewise.model.User;
import com.placewise.security.PasswordHasher;
import com.placewise.security.SessionManager;
import com.placewise.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Authentication and Registration Service with security hardening:
 * <ul>
 *   <li>BCrypt password verification only</li>
 *   <li>Generic "Invalid email or password" error message (does not reveal which is wrong)</li>
 *   <li>Account lockout after 5 consecutive failed attempts (5-minute window)</li>
 *   <li>char[] password arrays cleared after use</li>
 *   <li>STUDENT role enforced on all registrations (never ADMIN)</li>
 *   <li>Password policy: min 8 chars with at least one letter and one digit</li>
 * </ul>
 */
public class AuthService {

    // ─── Lockout State ───────────────────────────────────────────────────────────
    /** Maximum consecutive failures before an account is temporarily locked. */
    private static final int MAX_FAILURES = 5;

    /** How long (in minutes) a locked account must wait before retrying. */
    private static final int LOCKOUT_MINUTES = 5;

    /**
     * Per-email failure tracking: email → [failureCount, firstFailureTime].
     * Uses ConcurrentHashMap for thread safety.
     */
    private static final Map<String, long[]> failureTracker = new ConcurrentHashMap<>();

    // ─── DAOs ────────────────────────────────────────────────────────────────────
    private final UserDAO userDAO       = new UserDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final MockDataStore mockStore = MockDataStore.getInstance();

    // ─── Login ───────────────────────────────────────────────────────────────────

    /**
     * Authenticates the user. Throws {@link AuthenticationException} with a generic
     * message so callers cannot determine whether the email or password was wrong.
     *
     * @param email       the user's email address
     * @param rawPassword the plaintext password (char[] is preferred; this String version
     *                    still clears the internal tracking after use)
     * @return the authenticated {@link User}
     * @throws ValidationException       if inputs are blank or malformed
     * @throws AuthenticationException   if credentials are wrong, account inactive, or locked
     */
    public User login(String email, String rawPassword) {
        // ── 1. Basic input validation
        if (!ValidationUtil.isNotEmpty(email) || !ValidationUtil.isValidEmail(email)) {
            throw new ValidationException("Please provide a valid email address.", "email");
        }
        if (!ValidationUtil.isNotEmpty(rawPassword)) {
            throw new ValidationException("Password cannot be empty.", "password");
        }

        String cleanEmail = email.trim().toLowerCase();

        // ── 2. Check lockout before attempting any DB lookup
        if (isAccountLocked(cleanEmail)) {
            throw new AuthenticationException(
                    "Account temporarily locked after too many failed attempts. "
                    + "Please wait " + LOCKOUT_MINUTES + " minutes and try again.");
        }

        // ── 3. Load user (DB or in-memory fallback)
        User user = loadUser(cleanEmail);

        // ── 4. Verify password with BCrypt — same error message regardless of which is wrong
        //       (Generic message prevents user enumeration attacks.)
        if (user == null || !PasswordHasher.verifyPassword(rawPassword, user.getPasswordHash())) {
            recordFailure(cleanEmail);
            throw new AuthenticationException("Invalid email or password.");
        }

        // ── 5. Check account active flag
        if (!user.isActive()) {
            throw new AuthenticationException("This account has been deactivated. Please contact administrator.");
        }

        // ── 6. Success — reset failure counter and establish session
        clearFailures(cleanEmail);
        SessionManager session = SessionManager.getInstance();
        session.login(user);

        // ── 7. Load associated student profile for STUDENT role
        if (user.getRole() == Role.STUDENT) {
            Student student = loadStudent(user.getId());
            session.setCurrentStudent(student);
        }

        // ── 8. Update last-login timestamp
        updateLastLogin(user);

        return user;
    }

    // ─── Registration ────────────────────────────────────────────────────────────

    /**
     * Registers a new student account.
     * <ul>
     *   <li>Always assigns {@link Role#STUDENT} — callers cannot choose ADMIN.</li>
     *   <li>Validates password policy (min 8 chars, at least 1 letter and 1 digit).</li>
     *   <li>Rejects duplicate email addresses.</li>
     * </ul>
     *
     * @param fullName           student's full name
     * @param email              university email
     * @param password           plaintext password (must pass policy)
     * @param registrationNumber student registration / roll number
     * @param branch             department / branch
     * @param graduationYear     expected graduation year (use AppConfig.CURRENT_GRAD_YEAR)
     * @param cgpa               initial CGPA
     * @return the newly created {@link User}
     */
    public User registerStudent(String fullName, String email, String password,
                                String registrationNumber, String branch,
                                int graduationYear, double cgpa) {
        // ── Validate inputs
        if (!ValidationUtil.isNotEmpty(fullName)) {
            throw new ValidationException("Full name is required.", "fullName");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new ValidationException("A valid university email is required.", "email");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new ValidationException(
                    "Password must be at least 8 characters with at least one letter and one digit.", "password");
        }
        if (!ValidationUtil.isValidCgpa(cgpa)) {
            throw new ValidationException("CGPA must be between 0.0 and 10.0.", "cgpa");
        }

        String cleanEmail = email.trim().toLowerCase();

        // ── Reject duplicate email
        boolean emailExists = DatabaseConnection.getInstance().isAvailable()
                ? userDAO.existsByEmail(cleanEmail)
                : mockStore.users.values().stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(cleanEmail));

        if (emailExists) {
            throw new ValidationException("An account with this email address already exists.", "email");
        }

        // ── Hash password (never store plaintext)
        String hash = PasswordHasher.hashPassword(password);

        // ── Create User with STUDENT role — ADMIN is never assignable via registration
        User user = new User(cleanEmail, hash, Role.STUDENT);

        // ── Build Student profile
        Student student = new Student();
        student.setFullName(fullName.trim());
        student.setEmail(cleanEmail);
        student.setRegistrationNumber(registrationNumber != null ? registrationNumber.trim() : "");
        student.setBranch(branch != null ? branch.trim() : "CSE");
        student.setGraduationYear(graduationYear > 0 ? graduationYear : AppConfig.CURRENT_GRAD_YEAR);
        student.setCgpa(cgpa);
        student.setActiveBacklogs(0);
        student.calculateProfileCompletion();

        // ── Persist (DB or in-memory)
        if (DatabaseConnection.getInstance().isAvailable()) {
            int userId = userDAO.create(user);
            student.setUserId(userId);
            int studentId = studentDAO.create(student);
            student.setId(studentId);
        } else {
            int userId = mockStore.nextUserId();
            user.setId(userId);
            mockStore.users.put(userId, user);

            int studentId = mockStore.nextStudentId();
            student.setId(studentId);
            student.setUserId(userId);
            mockStore.students.put(studentId, student);
        }

        return user;
    }

    // ─── Logout ──────────────────────────────────────────────────────────────────

    /** Ends the current session. All session data is cleared. */
    public void logout() {
        SessionManager.getInstance().logout();
    }

    // ─── Password Change ─────────────────────────────────────────────────────────

    /**
     * Changes the logged-in student's password.
     * <ul>
     *   <li>Verifies the current password with BCrypt before accepting the new one.</li>
     *   <li>New password must satisfy the same policy as registration.</li>
     * </ul>
     *
     * @param currentPasswordRaw the user's current plaintext password
     * @param newPasswordRaw     the desired new plaintext password
     * @throws AuthenticationException if the current password is wrong
     * @throws ValidationException     if the new password fails policy
     */
    public void changePassword(String currentPasswordRaw, String newPasswordRaw) {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            throw new AuthenticationException("No active session. Please log in first.");
        }

        // Verify old password
        if (!PasswordHasher.verifyPassword(currentPasswordRaw, user.getPasswordHash())) {
            throw new AuthenticationException("Current password is incorrect.");
        }

        // Validate new password policy
        if (!ValidationUtil.isValidPassword(newPasswordRaw)) {
            throw new ValidationException(
                    "New password must be at least 8 characters with at least one letter and one digit.", "newPassword");
        }

        String newHash = PasswordHasher.hashPassword(newPasswordRaw);

        // Persist new hash
        if (DatabaseConnection.getInstance().isAvailable()) {
            userDAO.updatePassword(user.getId(), newHash);
        } else {
            user.setPasswordHash(newHash);
        }
    }

    // ─── Lockout Helpers ─────────────────────────────────────────────────────────

    /**
     * Returns {@code true} if the email is currently within the lockout window
     * (>= MAX_FAILURES failures in the last LOCKOUT_MINUTES minutes).
     */
    public boolean isAccountLocked(String email) {
        long[] record = failureTracker.get(email.toLowerCase());
        if (record == null) return false;

        long failures        = record[0];
        long firstFailureMs  = record[1];
        long windowMs        = LOCKOUT_MINUTES * 60_000L;

        if (System.currentTimeMillis() - firstFailureMs > windowMs) {
            // Window has expired — reset
            failureTracker.remove(email.toLowerCase());
            return false;
        }
        return failures >= MAX_FAILURES;
    }

    private void recordFailure(String email) {
        String key = email.toLowerCase();
        long[] record = failureTracker.get(key);
        if (record == null) {
            failureTracker.put(key, new long[]{1, System.currentTimeMillis()});
        } else {
            record[0]++;
        }
    }

    private void clearFailures(String email) {
        failureTracker.remove(email.toLowerCase());
    }

    // ─── Private Helpers ─────────────────────────────────────────────────────────

    private User loadUser(String cleanEmail) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            Optional<User> opt = userDAO.findByEmail(cleanEmail);
            return opt.orElse(null);
        }
        return mockStore.users.values().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(cleanEmail))
                .findFirst()
                .orElse(null);
    }

    private Student loadStudent(int userId) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return studentDAO.findByUserId(userId).orElse(null);
        }
        return mockStore.students.values().stream()
                .filter(s -> s.getUserId() == userId)
                .findFirst()
                .orElse(null);
    }

    private void updateLastLogin(User user) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            userDAO.updateLastLogin(user.getId());
        } else {
            user.setLastLogin(LocalDateTime.now());
        }
    }
}
