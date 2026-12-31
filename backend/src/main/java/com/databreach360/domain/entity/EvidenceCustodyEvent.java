package com.databreach360.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "Evidence_Custody_Events", indexes =
    @Index(name = "ix_evidence_custody_evidence_time", columnList = "evidence_id, occurred_at"))
public class EvidenceCustodyEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "evidence_id", nullable = false) private Long evidenceId;
    @Column(name = "actor_user_id", nullable = false) private Long actorUserId;
    @Column(name = "event_type", nullable = false, length = 40) private String eventType;
    @Column(length = 1000) private String details;
    @Column(name = "occurred_at", nullable = false, updatable = false) private Instant occurredAt;

    protected EvidenceCustodyEvent() {}
    public EvidenceCustodyEvent(Long evidenceId, Long actorUserId, String eventType, String details) {
        this.evidenceId = evidenceId; this.actorUserId = actorUserId;
        this.eventType = eventType; this.details = details;
    }
    @PrePersist void onCreate() { occurredAt = Instant.now(); }
    public Long getId() { return id; }
    public Long getEvidenceId() { return evidenceId; }
    public Long getActorUserId() { return actorUserId; }
    public String getEventType() { return eventType; }
    public String getDetails() { return details; }
    public Instant getOccurredAt() { return occurredAt; }
}
