package com.databreach360.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record CreateIncidentTaskRequest(
    @NotBlank @Size(max=180) String title,
    @Size(max=3000) String description,
    Long assignedToUserId,
    Instant dueAt
) {}
