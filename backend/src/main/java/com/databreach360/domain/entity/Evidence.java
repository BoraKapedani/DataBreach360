package com.databreach360.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "Evidence", indexes = {
    @Index(name = "ix_evidence_incident_id", columnList = "incident_id"),
    @Index(name = "ix_evidence_sha256", columnList = "sha256")
})
public class Evidence {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private Long incidentId;
    @Column(nullable = false, length = 180) private String fileName;
    @Column(nullable = false, length = 100) private String mediaType;
    @Column(nullable = false) private Long fileSizeBytes;
    @Column(nullable = false, length = 64) private String sha256;
    @Column(nullable = false, length = 500) private String storageKey;
    @Column(nullable = false) private Long uploadedByUserId;
    @Column(nullable = false, updatable = false) private Instant recordedAt;

    protected Evidence() {}
    public Evidence(Long incidentId, String fileName, String mediaType, Long fileSizeBytes,
                    String sha256, String storageKey, Long uploadedByUserId) {
        this.incidentId = incidentId; this.fileName = fileName; this.mediaType = mediaType;
        this.fileSizeBytes = fileSizeBytes; this.sha256 = sha256;
        this.storageKey = storageKey; this.uploadedByUserId = uploadedByUserId;
    }
    @PrePersist void onCreate() { recordedAt = Instant.now(); }
    public Long getId() { return id; }
    public Long getIncidentId() { return incidentId; }
    public String getFileName() { return fileName; }
    public String getMediaType() { return mediaType; }
    public Long getFileSizeBytes() { return fileSizeBytes; }
    public String getSha256() { return sha256; }
    public String getStorageKey() { return storageKey; }
    public Long getUploadedByUserId() { return uploadedByUserId; }
    public Instant getRecordedAt() { return recordedAt; }
}
