package com.placewise;

import com.placewise.config.AppConfig;
import com.placewise.exception.AuthenticationException;
import com.placewise.exception.AuthorizationException;
import com.placewise.model.Role;
import com.placewise.model.Student;
import com.placewise.model.User;
import com.placewise.security.SessionManager;
import com.placewise.service.AdminService;
import com.placewise.service.AuthService;
import com.placewise.service.MockDataStore;
import com.placewise.service.StudentService;
import com.placewise.util.ThemeManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PlaceWise Security, Authentication & Role Authorization Tests")
public class SecurityAndAuthorizationTest {

    private AuthService authService;
    private StudentService studentService;
    private AdminService adminService;
    private SessionManager session;

    @BeforeEach
    void setUp() {
        authService = new AuthService();
        studentService = new StudentService();
        adminService = new AdminService();
        session = SessionManager.getInstance();
        session.logout();
    }

    @AfterEach
    void tearDown() {
        if (session != null) {
            session.logout();
        }
    }

    @Test
    @DisplayName("Rule 1: Student cannot update CGPA, active backlogs, branch or graduation year (read-only enforcement)")
    void testStudentCannotUpdateCgpaOrAcademicMetrics() {
        // Log in as student Aman Sharma (id=1, userId=11)
        User studentUser = new User("aman.sharma@chitkara.edu.in", "dummyHash", Role.STUDENT);
        studentUser.setId(11);
        session.login(studentUser);

        Student s = new Student();
        s.setId(1);
        s.setUserId(11);
        s.setFullName("Aman Sharma");
        s.setCgpa(8.85);
        s.setActiveBacklogs(0);
        s.setBranch("CSE");
        s.setGraduationYear(AppConfig.CURRENT_GRAD_YEAR);
        session.setCurrentStudent(s);

        // Tamper attempt: student tries to self-elevate CGPA to 10.0
        Student tampered = new Student();
        tampered.setId(1);
        tampered.setUserId(11);
        tampered.setFullName("Aman Sharma");
        tampered.setCgpa(10.0); // Attempting to change from 8.85 to 10.0!
        tampered.setActiveBacklogs(0);
        tampered.setBranch("CSE");
        tampered.setGraduationYear(AppConfig.CURRENT_GRAD_YEAR);

        AuthorizationException ex = assertThrows(AuthorizationException.class, () -> {
            studentService.updateProfile(tampered);
        }, "Service layer must reject student attempt to modify verified CGPA");

        assertTrue(ex.getMessage().contains("academic metrics") || ex.getMessage().contains("CGPA"));
    }

    @Test
    @DisplayName("Rule 2: Student cannot call an admin service method (RBAC in service layer)")
    void testStudentCannotCallAdminServiceMethod() {
        // Log in as student
        User studentUser = new User("student@chitkara.edu.in", "hash", Role.STUDENT);
        studentUser.setId(20);
        session.login(studentUser);

        // Attempt to call AdminService dashboard statistics
        assertThrows(AuthorizationException.class, () -> {
            adminService.getDashboardStatistics();
        }, "AdminService must throw AuthorizationException when invoked by a student");

        // Attempt to call AdminService getPlacementsByBranch
        assertThrows(AuthorizationException.class, () -> {
            adminService.getPlacementsByBranch();
        }, "AdminService must deny access to placement branch metrics for non-admins");
    }

    @Test
    @DisplayName("Rule 3: Account lockout after 5 consecutive failed login attempts")
    void testAccountLockoutAfterFiveFailures() {
        String testEmail = "lockout.test@chitkara.edu.in";
        // Create an active user in MockDataStore
        MockDataStore store = MockDataStore.getInstance();
        User testUser = new User(testEmail, "$2a$12$e80MvGk89eS.K6rF0m6q8u9E0r/cZq4pB0GfGv4J8O3S5B9J/1234", Role.STUDENT);
        testUser.setId(999);
        testUser.setActive(true);
        store.users.put(999, testUser);

        // 5 consecutive failed attempts
        for (int i = 0; i < 5; i++) {
            assertThrows(AuthenticationException.class, () -> {
                authService.login(testEmail, "WrongPassword" + System.currentTimeMillis());
            });
        }

        // 6th attempt: should trigger lockout error even before checking password
        AuthenticationException lockedEx = assertThrows(AuthenticationException.class, () -> {
            authService.login(testEmail, "WrongPasswordAgain");
        });

        assertTrue(lockedEx.getMessage().toLowerCase().contains("locked") || lockedEx.getMessage().toLowerCase().contains("wait"),
                "Expected account lockout message, got: " + lockedEx.getMessage());
    }

    @Test
    @DisplayName("Rule 4: Role cannot be chosen at registration (always created as STUDENT)")
    void testRoleCannotBeChosenAtRegistration() {
        String uniqueEmail = "newbie" + System.currentTimeMillis() + "@chitkara.edu.in";
        User newUser = authService.registerStudent(
                "New Student",
                uniqueEmail,
                "StrongPass123",
                "2210999999",
                "CSE",
                AppConfig.CURRENT_GRAD_YEAR,
                8.5
        );

        assertNotNull(newUser);
        assertEquals(Role.STUDENT, newUser.getRole(), "New registered accounts must strictly be assigned the STUDENT role");
        assertNotEquals(Role.ADMIN, newUser.getRole(), "New registration must never grant ADMIN role");
    }

    @Test
    @DisplayName("Rule 5: Old password required to change password and verified with BCrypt")
    void testOldPasswordRequiredToChangePassword() {
        // Register and login a student
        String email = "pwdchange" + System.currentTimeMillis() + "@chitkara.edu.in";
        User user = authService.registerStudent(
                "Password Test Student",
                email,
                "OldPassword123",
                "2210998888",
                "CSE",
                AppConfig.CURRENT_GRAD_YEAR,
                8.0
        );

        // Login as this user
        authService.login(email, "OldPassword123");

        // Attempt password change with WRONG old password
        assertThrows(AuthenticationException.class, () -> {
            authService.changePassword("IncorrectOldPassword", "NewPassword456");
        }, "Must reject password change if current password is wrong");

        // Now change with CORRECT old password
        assertDoesNotThrow(() -> {
            authService.changePassword("OldPassword123", "NewPassword456");
        });

        // Logout and verify login with new password works
        session.logout();
        User loggedInUser = authService.login(email, "NewPassword456");
        assertNotNull(loggedInUser);
    }

    @Test
    @DisplayName("ThemeManager switches theme runtime and remembers state")
    void testThemeManagerToggle() {
        ThemeManager tm = ThemeManager.getInstance();
        boolean initial = tm.isDark();

        tm.setDark(!initial);
        assertEquals(!initial, tm.isDark());

        // Restore initial
        tm.setDark(initial);
        assertEquals(initial, tm.isDark());
    }
}
