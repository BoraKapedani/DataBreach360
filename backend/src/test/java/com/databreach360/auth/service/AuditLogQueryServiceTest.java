package com.databreach360.auth.service;

import com.databreach360.domain.entity.AuditLog;
import com.databreach360.repository.AuditLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuditLogQueryServiceTest {
    private AuditLogRepository repository;
    private AuditLogQueryService service;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        repository = mock(AuditLogRepository.class);
        service = new AuditLogQueryService(repository);
        authentication = mock(Authentication.class);
    }

    @Test
    void rejectsUsersWithoutAuditReadPermission() {
        doReturn(List.of(new SimpleGrantedAuthority("INCIDENTS_READ")))
            .when(authentication).getAuthorities();

        assertThrows(ResponseStatusException.class, () -> service.list(authentication, 0, 25));
        verifyNoInteractions(repository);
    }

    @Test
    void returnsNewestFirstPagedAuditEntries() {
        doReturn(List.of(new SimpleGrantedAuthority("AUDIT_LOGS_READ")))
            .when(authentication).getAuthorities();
        AuditLog log = new AuditLog(7L, "INCIDENT_CREATED", "INCIDENT", "42",
            "Created DB360-ABC", "192.0.2.10");
        when(repository.findAllByOrderByOccurredAtDesc(any()))
            .thenReturn(new PageImpl<>(List.of(log)));

        var result = service.list(authentication, 0, 25);

        assertEquals(1, result.getTotalElements());
        assertEquals("INCIDENT_CREATED", result.getContent().get(0).action());
        assertEquals(7L, result.getContent().get(0).actorUserId());
        verify(repository).findAllByOrderByOccurredAtDesc(any());
    }

    @Test
    void rejectsInvalidPagination() {
        doReturn(List.of(new SimpleGrantedAuthority("AUDIT_LOGS_READ")))
            .when(authentication).getAuthorities();

        assertThrows(ResponseStatusException.class, () -> service.list(authentication, 0, 101));
        assertThrows(ResponseStatusException.class, () -> service.list(authentication, -1, 25));
        verifyNoInteractions(repository);
    }
}
