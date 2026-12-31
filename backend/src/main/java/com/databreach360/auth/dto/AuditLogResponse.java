package com.databreach360.auth.dto;

import com.databreach360.domain.entity.AuditLog;
import java.time.Instant;

public record AuditLogResponse(
    Long id,
    Long actorUserId,
    String action,
    String resourceType,
    String resourceId,
    String summary,
    String sourceIp,
    Instant occurredAt
) {
    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(log.getId(), log.getActorUserId(), log.getAction(),
            log.getResourceType(), log.getResourceId(), log.getSummary(),
            log.getSourceIp(), log.getOccurredAt());
    }
}
