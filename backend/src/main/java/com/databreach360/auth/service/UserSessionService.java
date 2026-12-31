package com.databreach360.auth.service;

import com.databreach360.auth.dto.SessionResponse;
import com.databreach360.domain.entity.UserSession;
import com.databreach360.repository.UserSessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;

@Service
public class UserSessionService {
    private final UserSessionRepository sessions;
    public UserSessionService(UserSessionRepository sessions) { this.sessions = sessions; }

    @Transactional
    public void register(Long userId, String tokenId, Instant issuedAt, Instant expiresAt,
            String sourceIp, String userAgent) {
        String safeAgent = userAgent == null ? null : userAgent.substring(0, Math.min(500, userAgent.length()));
        sessions.save(new UserSession(userId, tokenId, issuedAt, expiresAt, sourceIp, safeAgent));
    }

    @Transactional(readOnly = true)
    public boolean isValid(String tokenId, Long userId, Instant now) {
        if (tokenId == null || userId == null) return false;
        return sessions.findByTokenId(tokenId)
            .filter(s -> s.getUserId().equals(userId) && s.isActiveAt(now)).isPresent();
    }

    @Transactional
    public void revokeCurrent(String tokenId, Long userId) {
        sessions.findByTokenId(tokenId)
            .filter(s -> s.getUserId().equals(userId))
            .ifPresent(s -> s.revoke(Instant.now()));
    }

    @Transactional(readOnly = true)
    public List<SessionResponse> list(Long userId, String currentTokenId) {
        Instant now = Instant.now();
        return sessions.findByUserIdOrderByIssuedAtDesc(userId).stream()
            .map(s -> new SessionResponse(s.getId(), s.getIssuedAt(), s.getExpiresAt(),
                s.getRevokedAt(), s.getSourceIp(), s.getUserAgent(),
                s.getTokenId().equals(currentTokenId), s.isActiveAt(now)))
            .toList();
    }

    @Transactional
    public void revoke(Long userId, Long sessionId) {
        UserSession session = sessions.findByIdAndUserId(sessionId, userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found"));
        session.revoke(Instant.now());
    }
}
