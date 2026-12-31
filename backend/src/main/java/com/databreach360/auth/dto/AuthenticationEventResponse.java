package com.databreach360.auth.dto;

import com.databreach360.domain.entity.AuthenticationEvent;
import java.time.Instant;

public record AuthenticationEventResponse(
    Long id, Long userId, String email, boolean success,
    String sourceIp, String userAgent, Instant occurredAt
) {
    public static AuthenticationEventResponse from(AuthenticationEvent event) {
        return new AuthenticationEventResponse(event.getId(), event.getUserId(),
            event.getEmail(), event.isSuccess(), event.getSourceIp(),
            event.getUserAgent(), event.getOccurredAt());
    }
}
