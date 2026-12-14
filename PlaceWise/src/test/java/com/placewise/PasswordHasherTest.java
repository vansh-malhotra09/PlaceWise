package com.placewise;

import com.placewise.security.PasswordHasher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BCrypt Security & Password Hashing Tests")
public class PasswordHasherTest {

    @Test
    @DisplayName("Password hashing produces unique salts and matches plaintext")
    void testHashAndVerify() {
        String password = "student123Secure!";
        String hash1 = PasswordHasher.hashPassword(password);
        String hash2 = PasswordHasher.hashPassword(password);

        assertNotNull(hash1);
        assertNotNull(hash2);
        assertNotEquals(hash1, hash2, "BCrypt salts must ensure different hashes for same password");

        assertTrue(PasswordHasher.verifyPassword(password, hash1));
        assertTrue(PasswordHasher.verifyPassword(password, hash2));
        assertFalse(PasswordHasher.verifyPassword("wrongPassword", hash1));
    }
}
