package com.databreach360.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "Authentication_Events", indexes = {
    @Index(name = "ix_auth_events_occurred_at", columnList = "occurred_at"),
    @Index(name = "ix_auth_events_email", columnList = "email"),
    @Index(name = "ix_auth_events_success", columnList = "success")
})
public class AuthenticationEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id") private Long userId;
    @Column(nullable = false, length = 254) private String email;
    @Column(nullable = false) private boolean success;
    @Column(name = "source_ip", length = 45) private String sourceIp;
    @Column(name = "user_agent", length = 500) private String userAgent;
    @Column(name = "occurred_at", nullable = false, updatable = false) private Instant occurredAt;

    protected AuthenticationEvent() {}
    public AuthenticationEvent(Long userId, String email, boolean success, String sourceIp, String userAgent) {
        this.userId = userId; this.email = email; this.success = success;
        this.sourceIp = sourceIp; this.userAgent = userAgent;
    }
    @PrePersist void onCreate() { occurredAt = Instant.now(); }
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getEmail() { return email; }
    public boolean isSuccess() { return success; }
    public String getSourceIp() { return sourceIp; }
    public String getUserAgent() { return userAgent; }
    public Instant getOccurredAt() { return occurredAt; }
}
