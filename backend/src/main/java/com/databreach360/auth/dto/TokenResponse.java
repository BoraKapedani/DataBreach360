package com.databreach360.auth.dto;

import java.time.Instant;
import java.util.List;

public record TokenResponse(
    String accessToken,
    String tokenType,
    Instant expiresAt,
    String fullName,
    String email,
    List<String> roles,
    List<String> permissions
) {}
