package com.databreach360.auth.dto;

import com.databreach360.domain.enums.IncidentStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeIncidentStatusRequest(@NotNull IncidentStatus status) {}
