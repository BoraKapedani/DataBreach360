package com.databreach360.auth.service;

import com.databreach360.domain.entity.UserSession;
import com.databreach360.repository.UserSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserSessionServiceTest {
    private UserSessionRepository repository;
    private UserSessionService service;

    @BeforeEach
    void setUp() {
        repository = mock(UserSessionRepository.class);
        service = new UserSessionService(repository);
    }

    @Test
    void acceptsOnlyAnExistingActiveSessionOwnedByTheTokenUser() {
        Instant now = Instant.parse("2026-12-31T12:00:00Z");
        UserSession active = new UserSession(7L, "token-1", now.minusSeconds(30),
            now.plusSeconds(300), "127.0.0.1", "test-agent");
        when(repository.findByTokenId("token-1")).thenReturn(Optional.of(active));
        assertTrue(service.isValid("token-1", 7L, now));
        assertFalse(service.isValid("token-1", 8L, now));
        assertFalse(service.isValid("missing", 7L, now));
        assertFalse(service.isValid(null, 7L, now));
        assertFalse(service.isValid("token-1", null, now));
    }

    @Test
    void rejectsRevokedAndExpiredSessions() {
        Instant now = Instant.parse("2026-12-31T12:00:00Z");
        UserSession revoked = new UserSession(7L, "revoked", now.minusSeconds(60),
            now.plusSeconds(300), null, null);
        revoked.revoke(now.minusSeconds(1));
        UserSession expired = new UserSession(7L, "expired", now.minusSeconds(600),
            now.minusSeconds(1), null, null);
        when(repository.findByTokenId("revoked")).thenReturn(Optional.of(revoked));
        when(repository.findByTokenId("expired")).thenReturn(Optional.of(expired));
        assertFalse(service.isValid("revoked", 7L, now));
        assertFalse(service.isValid("expired", 7L, now));
    }

    @Test
    void revokesOnlyTheOwnedSessionAndReturnsNotFoundForOtherUsers() {
        Instant now = Instant.now();
        UserSession owned = new UserSession(7L, "owned", now.minusSeconds(5),
            now.plusSeconds(300), null, null);
        when(repository.findByIdAndUserId(11L, 7L)).thenReturn(Optional.of(owned));
        service.revoke(7L, 11L);
        assertNotNull(owned.getRevokedAt());

        when(repository.findByIdAndUserId(12L, 7L)).thenReturn(Optional.empty());
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.revoke(7L, 12L));
        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void boundsUserAgentAndListsSessionsWithoutExposingTokenIdentifiers() {
        String longAgent = "a".repeat(700);
        when(repository.save(any(UserSession.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Instant issued = Instant.now();
        service.register(7L, "opaque-token-id", issued, issued.plusSeconds(900),
            "127.0.0.1", longAgent);
        var captor = org.mockito.ArgumentCaptor.forClass(UserSession.class);
        verify(repository).save(captor.capture());
        assertEquals(500, captor.getValue().getUserAgent().length());

        when(repository.findByUserIdOrderByIssuedAtDesc(7L)).thenReturn(List.of(captor.getValue()));
        var response = service.list(7L, "opaque-token-id");
        assertEquals(1, response.size());
        assertTrue(response.get(0).current());
        assertTrue(response.get(0).active());
    }

    @Test
    void logoutRevokesOnlyTheMatchingUsersSessionAndIsIdempotent() {
        Instant now = Instant.now();
        UserSession owned = new UserSession(7L, "logout-token", now.minusSeconds(5),
            now.plusSeconds(300), null, null);
        when(repository.findByTokenId("logout-token")).thenReturn(Optional.of(owned));

        service.revokeCurrent("logout-token", 8L);
        assertNull(owned.getRevokedAt());

        service.revokeCurrent("logout-token", 7L);
        Instant firstRevocation = owned.getRevokedAt();
        assertNotNull(firstRevocation);

        service.revokeCurrent("logout-token", 7L);
        assertEquals(firstRevocation, owned.getRevokedAt());
    }

    @Test
    void doesNotAllowARevokedSessionToBecomeActiveAgain() {
        Instant now = Instant.now();
        UserSession session = new UserSession(7L, "already-revoked", now.minusSeconds(60),
            now.plusSeconds(300), null, null);
        Instant revokedAt = now.minusSeconds(10);
        session.revoke(revokedAt);
        session.revoke(now);
        assertEquals(revokedAt, session.getRevokedAt());
        assertFalse(session.isActiveAt(now));
    }

}
