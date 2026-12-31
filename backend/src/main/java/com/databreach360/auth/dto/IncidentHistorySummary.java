package com.databreach360.auth.dto;

import com.databreach360.domain.entity.IncidentHistory;
import java.time.Instant;

public record IncidentHistorySummary(
    Long id, Long actorUserId, String eventType, String fromStatus,
    String toStatus, String details, Instant occurredAt
) {
    public static IncidentHistorySummary from(IncidentHistory item) {
        return new IncidentHistorySummary(item.getId(), item.getActorUserId(), item.getEventType(),
            item.getFromStatus(), item.getToStatus(), item.getDetails(), item.getOccurredAt());
    }
}
