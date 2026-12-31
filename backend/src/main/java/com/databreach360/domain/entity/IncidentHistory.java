package com.databreach360.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "Incident_History", indexes = @Index(name = "ix_incident_history_incident", columnList = "incident_id, occurred_at"))
public class IncidentHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "incident_id", nullable = false) private Long incidentId;
    @Column(name = "actor_user_id", nullable = false) private Long actorUserId;
    @Column(name = "event_type", nullable = false, length = 40) private String eventType;
    @Column(name = "from_status", length = 30) private String fromStatus;
    @Column(name = "to_status", length = 30) private String toStatus;
    @Column(length = 1000) private String details;
    @Column(name = "occurred_at", nullable = false, updatable = false) private Instant occurredAt;

    protected IncidentHistory() {}
    public IncidentHistory(Long incidentId, Long actorUserId, String eventType,
                           String fromStatus, String toStatus, String details) {
        this.incidentId = incidentId; this.actorUserId = actorUserId; this.eventType = eventType;
        this.fromStatus = fromStatus; this.toStatus = toStatus; this.details = details;
    }
    @PrePersist void onCreate() { occurredAt = Instant.now(); }
    public Long getId() { return id; }
    public Long getIncidentId() { return incidentId; }
    public Long getActorUserId() { return actorUserId; }
    public String getEventType() { return eventType; }
    public String getFromStatus() { return fromStatus; }
    public String getToStatus() { return toStatus; }
    public String getDetails() { return details; }
    public Instant getOccurredAt() { return occurredAt; }
}
