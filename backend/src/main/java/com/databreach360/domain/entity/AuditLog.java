package com.databreach360.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "Audit_Logs", indexes = {
    @Index(name = "ix_audit_logs_occurred_at", columnList = "occurred_at"),
    @Index(name = "ix_audit_logs_actor", columnList = "actor_user_id"),
    @Index(name = "ix_audit_logs_resource", columnList = "resource_type,resource_id")
})
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private Long actorUserId;
    @Column(nullable = false, length = 100) private String action;
    @Column(nullable = false, length = 80) private String resourceType;
    @Column(nullable = false, length = 80) private String resourceId;
    @Column(length = 1000) private String summary;
    @Column(length = 45) private String sourceIp;
    @Column(nullable = false, updatable = false) private Instant occurredAt;

    protected AuditLog() {}
    public AuditLog(Long actorUserId, String action, String resourceType,
                    String resourceId, String summary, String sourceIp) {
        this.actorUserId = actorUserId; this.action = action; this.resourceType = resourceType;
        this.resourceId = resourceId; this.summary = summary; this.sourceIp = sourceIp;
    }
    @PrePersist void onCreate() { occurredAt = Instant.now(); }
    public Long getId() { return id; }
    public Long getActorUserId() { return actorUserId; }
    public String getAction() { return action; }
    public String getResourceType() { return resourceType; }
    public String getResourceId() { return resourceId; }
    public String getSummary() { return summary; }
    public String getSourceIp() { return sourceIp; }
    public Instant getOccurredAt() { return occurredAt; }
}
