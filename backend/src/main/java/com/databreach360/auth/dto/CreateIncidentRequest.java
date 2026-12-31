package com.databreach360.auth.dto;

import com.databreach360.domain.enums.IncidentSeverity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateIncidentRequest(
    @NotBlank @Size(max = 180) String title,
    @NotBlank @Size(max = 5000) String description,
    @NotNull IncidentSeverity severity,
    @NotNull Long clientId
) {}
