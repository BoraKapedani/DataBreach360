package com.databreach360.auth.dto;

import com.databreach360.domain.entity.EvidenceCustodyEvent;
import java.time.Instant;

public record EvidenceCustodySummary(Long id, Long evidenceId, Long actorUserId,
    String eventType, String details, Instant occurredAt) {
    public static EvidenceCustodySummary from(EvidenceCustodyEvent e) {
        return new EvidenceCustodySummary(e.getId(), e.getEvidenceId(), e.getActorUserId(),
            e.getEventType(), e.getDetails(), e.getOccurredAt());
    }
}
