package com.databreach360.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "User_Sessions", uniqueConstraints =
    @UniqueConstraint(name = "uk_user_sessions_token_id", columnNames = "token_id"))
public class UserSession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(name = "token_id", nullable = false, length = 36) private String tokenId;
    @Column(name = "issued_at", nullable = false) private Instant issuedAt;
    @Column(name = "expires_at", nullable = false) private Instant expiresAt;
    @Column(name = "revoked_at") private Instant revokedAt;
    @Column(name = "source_ip", length = 45) private String sourceIp;
    @Column(name = "user_agent", length = 500) private String userAgent;

    protected UserSession() {}
    public UserSession(Long userId, String tokenId, Instant issuedAt, Instant expiresAt,
            String sourceIp, String userAgent) {
        this.userId = userId; this.tokenId = tokenId; this.issuedAt = issuedAt;
        this.expiresAt = expiresAt; this.sourceIp = sourceIp; this.userAgent = userAgent;
    }
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getTokenId() { return tokenId; }
    public Instant getIssuedAt() { return issuedAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getRevokedAt() { return revokedAt; }
    public String getSourceIp() { return sourceIp; }
    public String getUserAgent() { return userAgent; }
    public void revoke(Instant at) { if (revokedAt == null) revokedAt = at; }
    public boolean isActiveAt(Instant at) {
        return revokedAt == null && expiresAt.isAfter(at);
    }
}
