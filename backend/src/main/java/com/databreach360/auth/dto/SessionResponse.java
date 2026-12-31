package com.databreach360.auth.dto;

import java.time.Instant;

public record SessionResponse(
    Long id, Instant issuedAt, Instant expiresAt, Instant revokedAt,
    String sourceIp, String userAgent, boolean current, boolean active
) {}
