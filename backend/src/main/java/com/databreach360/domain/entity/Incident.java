package com.databreach360.domain.entity;

import com.databreach360.domain.enums.IncidentSeverity;
import com.databreach360.domain.enums.IncidentStatus;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "Incidents", indexes = {
    @Index(name = "ix_incidents_status", columnList = "status"),
    @Index(name = "ix_incidents_created_at", columnList = "created_at"),
    @Index(name = "ix_incidents_client_id", columnList = "client_id")
})
public class Incident {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 30) private String referenceCode;
    @Column(nullable = false, length = 180) private String title;
    @Column(nullable = false, length = 5000) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private IncidentStatus status = IncidentStatus.NEW;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private IncidentSeverity severity = IncidentSeverity.MEDIUM;
    @Column(nullable = false) private Long clientId;
    @Column(nullable = false) private Long reportedByUserId;
    private Long assignedToUserId;
    @Column(nullable = false, updatable = false) private Instant createdAt;
    @Column(nullable = false) private Instant updatedAt;
    @Version private Long version;

    protected Incident() {}
    public Incident(String referenceCode, String title, String description,
                    IncidentSeverity severity, Long clientId, Long reportedByUserId) {
        this.referenceCode = referenceCode; this.title = title; this.description = description;
        this.severity = severity; this.clientId = clientId; this.reportedByUserId = reportedByUserId;
    }
    @PrePersist void onCreate() { Instant now = Instant.now(); createdAt = now; updatedAt = now; }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }
    public Long getId() { return id; }
    public String getReferenceCode() { return referenceCode; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public IncidentStatus getStatus() { return status; }
    public IncidentSeverity getSeverity() { return severity; }
    public Long getClientId() { return clientId; }
    public Long getReportedByUserId() { return reportedByUserId; }
    public Long getAssignedToUserId() { return assignedToUserId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }
    public void updateDetails(String title, String description, IncidentSeverity severity) {
        this.title = title; this.description = description; this.severity = severity;
    }
    public void assignTo(Long userId) { assignedToUserId = userId; }
    public void changeStatus(IncidentStatus status) { this.status = status; }
}
