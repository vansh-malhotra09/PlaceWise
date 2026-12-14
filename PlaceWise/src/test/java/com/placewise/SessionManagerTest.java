package com.placewise;

import com.placewise.model.Role;
import com.placewise.model.Student;
import com.placewise.model.User;
import com.placewise.security.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User Session & Role Authorization Tests")
public class SessionManagerTest {

    private SessionManager session;

    @BeforeEach
    void setUp() {
        session = SessionManager.getInstance();
        session.logout();
    }

    @Test
    @DisplayName("Student login enforces student role and denies admin authorization")
    void testStudentRoleEnforcement() {
        User studentUser = new User("aman@chitkara.edu.in", "hash", Role.STUDENT);
        studentUser.setId(10);
        session.login(studentUser);

        Student s = new Student();
        s.setId(1);
        s.setFullName("Aman");
        session.setCurrentStudent(s);

        assertTrue(session.isLoggedIn());
        assertTrue(session.isStudent());
        assertFalse(session.isAdmin(), "Student user must not have admin access privileges");
        assertEquals(10, session.getCurrentUserId());
        assertEquals(1, session.getCurrentStudentId());
    }

    @Test
    @DisplayName("Admin login grants admin authorization and denies student authorization")
    void testAdminRoleEnforcement() {
        User adminUser = new User("admin@placewise.com", "hash", Role.ADMIN);
        adminUser.setId(1);
        session.login(adminUser);

        assertTrue(session.isLoggedIn());
        assertTrue(session.isAdmin(), "Admin user must have admin authorization");
        assertFalse(session.isStudent());
    }

    @Test
    @DisplayName("Logout clears session state")
    void testLogoutClearsSession() {
        User u = new User("test@chitkara.edu.in", "hash", Role.STUDENT);
        session.login(u);
        session.logout();

        assertFalse(session.isLoggedIn());
        assertNull(session.getCurrentUser());
        assertNull(session.getCurrentStudent());
    }
}
