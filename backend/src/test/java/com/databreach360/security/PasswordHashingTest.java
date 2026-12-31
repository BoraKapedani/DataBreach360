package com.databreach360.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;

class PasswordHashingTest {
    @Test
    void passwordIsStoredAsOneWayHash() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        String password = "A-strong-test-password-2026";
        String hash = encoder.encode(password);

        assertNotEquals(password, hash);
        assertTrue(encoder.matches(password, hash));
        assertFalse(encoder.matches("incorrect-password", hash));
    }
}
