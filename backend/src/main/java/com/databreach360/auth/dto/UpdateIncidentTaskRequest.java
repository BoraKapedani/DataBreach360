package com.databreach360.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record UpdateIncidentTaskRequest(
    @NotBlank @Size(max=180) String title,
    @Size(max=3000) String description,
    @NotNull String status,
    Long assignedToUserId,
    Instant dueAt
) {}
