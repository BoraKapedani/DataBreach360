package com.databreach360.security;

import org.springframework.security.oauth2.jwt.Jwt;

/** Safely reads the numeric user identifier from a JWT claim. */
public final class JwtUserId {
    private JwtUserId() {}

    public static Long from(Jwt jwt) {
        if (jwt == null) return null;
        Object value = jwt.getClaims().get("uid");
        return value instanceof Number number ? number.longValue() : null;
    }
}
