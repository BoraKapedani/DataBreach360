package com.databreach360.auth.dto;

import com.databreach360.domain.entity.User;
import java.time.Instant;
import java.util.List;

public record UserSummary(
    Long id, String fullName, String email, boolean enabled,
    List<String> roles, Instant createdAt
) {
    public static UserSummary from(User user) {
        return new UserSummary(
            user.getId(), user.getFullName(), user.getEmail(), user.isEnabled(),
            user.getRoles().stream().map(role -> role.getCode()).sorted().toList(),
            user.getCreatedAt()
        );
    }
}
