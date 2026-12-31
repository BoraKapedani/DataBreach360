package com.databreach360.auth.dto;

import com.databreach360.domain.entity.Incident;
import com.databreach360.domain.enums.IncidentSeverity;
import com.databreach360.domain.enums.IncidentStatus;
import java.time.Instant;

public record IncidentSummary(
    Long id, String referenceCode, String title, String description,
    IncidentStatus status, IncidentSeverity severity, Long clientId,
    Long reportedByUserId, Long assignedToUserId, Instant createdAt, Instant updatedAt
) {
    public static IncidentSummary from(Incident incident) {
        return new IncidentSummary(incident.getId(), incident.getReferenceCode(), incident.getTitle(),
            incident.getDescription(), incident.getStatus(), incident.getSeverity(), incident.getClientId(),
            incident.getReportedByUserId(), incident.getAssignedToUserId(),
            incident.getCreatedAt(), incident.getUpdatedAt());
    }
}
