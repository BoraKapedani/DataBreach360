package com.databreach360.auth.dto;

import com.databreach360.domain.entity.IncidentTask;
import java.time.Instant;

public record IncidentTaskSummary(Long id,Long incidentId,String title,String description,String status,
    Long assignedToUserId,Long createdByUserId,Instant dueAt,Instant createdAt,Instant updatedAt) {
    public static IncidentTaskSummary from(IncidentTask t){return new IncidentTaskSummary(t.getId(),t.getIncidentId(),
        t.getTitle(),t.getDescription(),t.getStatus(),t.getAssignedToUserId(),t.getCreatedByUserId(),
        t.getDueAt(),t.getCreatedAt(),t.getUpdatedAt());}
}
