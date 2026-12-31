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
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EvidenceServiceCustodyTenantTest {
    private EvidenceRepository evidence;
    private EvidenceCustodyEventRepository custody;
    private IncidentRepository incidents;
    private UserRepository users;
    private AuditLogRepository audit;
    private EvidenceStorageService storage;
    private EvidenceService service;
    private Authentication auth;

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
        when(auth.getName()).thenReturn("client.rep@example.test");
        doReturn(List.of(
            new SimpleGrantedAuthority("EVIDENCE_READ"),
            new SimpleGrantedAuthority("EVIDENCE_VERIFY_HASH"),
            new SimpleGrantedAuthority("CHAIN_OF_CUSTODY_MANAGE")
        )).when(auth).getAuthorities();

        User actor = mock(User.class);
        Client client = mock(Client.class);
        Role role = mock(Role.class);
        when(client.getId()).thenReturn(10L);
        when(role.getCode()).thenReturn("CLIENT_REPRESENTATIVE");
        when(actor.getClient()).thenReturn(client);
        when(actor.getRoles()).thenReturn(Set.of(role));
        when(users.findByEmailIgnoreCase("client.rep@example.test")).thenReturn(Optional.of(actor));

        Evidence item = mock(Evidence.class);
        when(item.getId()).thenReturn(55L);
        when(item.getIncidentId()).thenReturn(700L);
        when(evidence.findById(55L)).thenReturn(Optional.of(item));
        when(incidents.findByIdAndClientId(700L, 10L)).thenReturn(Optional.empty());
    }

    @Test
    void clientRepresentativeCannotVerifyOrReadCustodyForAnotherClientsEvidence() {
        ResponseStatusException verifyError = assertThrows(ResponseStatusException.class,
            () -> service.verify(55L, auth, "192.0.2.20"));
        assertEquals(404, verifyError.getStatusCode().value());

        ResponseStatusException historyError = assertThrows(ResponseStatusException.class,
            () -> service.history(55L, auth));
        assertEquals(404, historyError.getStatusCode().value());

        verify(incidents, times(2)).findByIdAndClientId(700L, 10L);
        verifyNoInteractions(storage, custody, audit);
    }
}
