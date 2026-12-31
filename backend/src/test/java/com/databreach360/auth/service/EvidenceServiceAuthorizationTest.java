package com.databreach360.auth.service;

import com.databreach360.domain.entity.Client;
import com.databreach360.domain.entity.Evidence;
import com.databreach360.domain.entity.Role;
import com.databreach360.domain.entity.User;
import com.databreach360.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EvidenceServiceAuthorizationTest {
    private EvidenceRepository evidence;
    private IncidentRepository incidents;
    private UserRepository users;
    private EvidenceStorageService storage;
    private EvidenceService service;
    private Authentication auth;

    @BeforeEach
    void setUp() {
        evidence = mock(EvidenceRepository.class);
        EvidenceCustodyEventRepository custody = mock(EvidenceCustodyEventRepository.class);
        incidents = mock(IncidentRepository.class);
        users = mock(UserRepository.class);
        AuditLogRepository audit = mock(AuditLogRepository.class);
        storage = mock(EvidenceStorageService.class);
        service = new EvidenceService(evidence, custody, incidents, users, audit, storage);
        auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("client.rep@example.test");
        doReturn(List.of(
            new SimpleGrantedAuthority("EVIDENCE_READ"),
            new SimpleGrantedAuthority("INCIDENTS_READ")
        )).when(auth).getAuthorities();
    }

    @Test
    void clientRepresentativeCannotDownloadEvidenceFromAnotherClient() throws Exception {
        Client ownClient = mock(Client.class);
        when(ownClient.getId()).thenReturn(10L);
        User user = new User("Client Rep", "client.rep@example.test", "hash");
        user.assignClient(ownClient);
        user.addRole(new Role("CLIENT_REPRESENTATIVE", "Client Representative", ""));
        when(users.findByEmailIgnoreCase("client.rep@example.test")).thenReturn(Optional.of(user));

        Evidence item = new Evidence(700L, "evidence.pdf", "application/pdf", 128L,
            "a".repeat(64), "00000000-0000-0000-0000-000000000001", 5L);
        when(evidence.findById(55L)).thenReturn(Optional.of(item));
        when(incidents.findByIdAndClientId(700L, 10L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.download(55L, auth));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(storage, never()).load(anyString());
    }

    @Test
    void evidenceDownloadRequiresBothEvidenceAndIncidentReadPermissions() {
        doReturn(List.of(new SimpleGrantedAuthority("EVIDENCE_READ"))).when(auth).getAuthorities();

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.download(55L, auth));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verifyNoInteractions(users, evidence, incidents, storage);
    }
}
