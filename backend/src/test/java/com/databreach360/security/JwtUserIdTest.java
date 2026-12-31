package com.databreach360.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import java.time.Instant;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class JwtUserIdTest {
    private Jwt token(Object uid) {
        return new Jwt("token", Instant.parse("2026-12-31T12:00:00Z"),
            Instant.parse("2026-12-31T12:15:00Z"), Map.of("alg", "HS256"),
            Map.of("uid", uid));
    }

    @Test
    void readsIntegerAndLongClaimsWithoutClassCastFailures() {
        assertEquals(42L, JwtUserId.from(token(42)));
        assertEquals(42L, JwtUserId.from(token(42L)));
    }

    @Test
    void rejectsMissingOrNonNumericClaims() {
        assertNull(JwtUserId.from(token("42")));
        assertNull(JwtUserId.from(null));
    }
}
