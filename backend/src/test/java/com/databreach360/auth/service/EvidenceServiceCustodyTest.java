package com.databreach360.auth.service;

import com.databreach360.domain.entity.*;
import com.databreach360.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EvidenceServiceCustodyTest {
    private EvidenceRepository evidence;
    private EvidenceCustodyEventRepository custody;
    private IncidentRepository incidents;
    private UserRepository users;
    private AuditLogRepository audit;
    private EvidenceStorageService storage;
    private EvidenceService service;
    private Authentication auth;
    private User actor;
    private Evidence item;

    @BeforeEach
    void setUp() {
        evidence = mock(EvidenceRepository.class);
        custody = mock(EvidenceCustodyEventRepository.class);
        incidents = mock(IncidentRepository.class);
        users = mock(UserRepository.class);
        audit = mock(AuditLogRepository.class);
        storage = mock(EvidenceStorageService.class);
        service = new EvidenceService(evidence, custody, incidents, users, audit, storage);

        auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("analyst@example.test");
        doReturn(List.of(
            new SimpleGrantedAuthority("EVIDENCE_READ"),
            new SimpleGrantedAuthority("EVIDENCE_VERIFY_HASH")
        )).when(auth).getAuthorities();

        actor = mock(User.class);
        when(actor.getId()).thenReturn(42L);
        when(actor.getRoles()).thenReturn(java.util.Set.of());
        when(users.findByEmailIgnoreCase("analyst@example.test")).thenReturn(Optional.of(actor));

        item = mock(Evidence.class);
        when(item.getId()).thenReturn(55L);
        when(item.getIncidentId()).thenReturn(700L);
        when(item.getStorageKey()).thenReturn("00000000-0000-0000-0000-000000000001");
        when(item.getSha256()).thenReturn("a".repeat(64));
        when(evidence.findById(55L)).thenReturn(Optional.of(item));
        when(incidents.findById(700L)).thenReturn(Optional.of(mock(Incident.class)));
    }

    @Test
    void successfulHashVerificationAppendsCustodyAndAuditEvents() throws Exception {
        when(storage.verify(item.getStorageKey(), item.getSha256())).thenReturn(true);

        assertTrue(service.verify(55L, auth, "192.0.2.10"));

        var custodyCaptor = org.mockito.ArgumentCaptor.forClass(EvidenceCustodyEvent.class);
        verify(custody).save(custodyCaptor.capture());
        assertEquals("HASH_VERIFIED", custodyCaptor.getValue().getEventType());
        assertEquals(55L, custodyCaptor.getValue().getEvidenceId());
        assertEquals(42L, custodyCaptor.getValue().getActorUserId());

        var auditCaptor = org.mockito.ArgumentCaptor.forClass(AuditLog.class);
        verify(audit).save(auditCaptor.capture());
        assertEquals("EVIDENCE_HASH_VERIFIED", auditCaptor.getValue().getAction());
        assertEquals("192.0.2.10", auditCaptor.getValue().getSourceIp());
    }

    @Test
    void failedHashVerificationIsAlsoRecordedAsAnImmutableCustodyEvent() throws Exception {
        when(storage.verify(item.getStorageKey(), item.getSha256())).thenReturn(false);

        assertFalse(service.verify(55L, auth, "192.0.2.11"));

        var custodyCaptor = org.mockito.ArgumentCaptor.forClass(EvidenceCustodyEvent.class);
        verify(custody).save(custodyCaptor.capture());
        assertEquals("HASH_MISMATCH", custodyCaptor.getValue().getEventType());

        var auditCaptor = org.mockito.ArgumentCaptor.forClass(AuditLog.class);
        verify(audit).save(auditCaptor.capture());
        assertEquals("EVIDENCE_HASH_MISMATCH", auditCaptor.getValue().getAction());
    }

    @Test
    void custodyHistoryRequiresBothEvidenceReadAndCustodyPermission() {
        doReturn(List.of(new SimpleGrantedAuthority("EVIDENCE_READ")))
            .when(auth).getAuthorities();

        assertThrows(ResponseStatusException.class, () -> service.history(55L, auth));

        verifyNoInteractions(users, evidence, incidents, custody);
    }
}
