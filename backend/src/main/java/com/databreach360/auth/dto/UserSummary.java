package com.databreach360.auth.dto;

import com.databreach360.domain.entity.User;
import java.time.Instant;
import java.util.List;

public record UserSummary(
    Long id, String fullName, String email, boolean enabled,
    List<String> roles, Long clientId, String clientName, Instant createdAt
) {
    public static UserSummary from(User user) {
        return new UserSummary(
            user.getId(), user.getFullName(), user.getEmail(), user.isEnabled(),
            user.getRoles().stream().map(role -> role.getCode()).sorted().toList(),
            user.getClient() == null ? null : user.getClient().getId(),
            user.getClient() == null ? null : user.getClient().getName(),
            user.getCreatedAt()
        );
    }
}
