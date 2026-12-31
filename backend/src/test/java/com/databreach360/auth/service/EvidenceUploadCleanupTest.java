package com.databreach360.auth.service;

import com.databreach360.domain.entity.*;
import com.databreach360.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EvidenceUploadCleanupTest {

    @Test
    void removesStoredFileWhenEvidencePersistenceFails() throws Exception {
        EvidenceRepository evidence = mock(EvidenceRepository.class);
        EvidenceCustodyEventRepository custody = mock(EvidenceCustodyEventRepository.class);
        IncidentRepository incidents = mock(IncidentRepository.class);
        UserRepository users = mock(UserRepository.class);
        AuditLogRepository audit = mock(AuditLogRepository.class);
        EvidenceStorageService storage = mock(EvidenceStorageService.class);

        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("analyst@example.test");
        doReturn(List.of(
            new SimpleGrantedAuthority("EVIDENCE_CREATE"),
            new SimpleGrantedAuthority("INCIDENTS_READ")
        )).when(auth).getAuthorities();

        User actor = mock(User.class);
        when(actor.getId()).thenReturn(42L);
        when(actor.getRoles()).thenReturn(java.util.Set.of());
        when(users.findByEmailIgnoreCase("analyst@example.test")).thenReturn(Optional.of(actor));
        when(incidents.findById(700L)).thenReturn(Optional.of(mock(Incident.class)));

        String storageKey = "00000000-0000-0000-0000-000000000001";
        when(storage.store(any(MultipartFile.class))).thenReturn(
            new EvidenceStorageService.StoredEvidence(
                storageKey, "evidence.pdf", "application/pdf", 12L, "a".repeat(64)));
        when(evidence.saveAndFlush(any(Evidence.class)))
            .thenThrow(new IllegalStateException("database unavailable"));

        EvidenceService service = new EvidenceService(
            evidence, custody, incidents, users, audit, storage);

        assertThrows(IllegalStateException.class,
            () -> service.upload(700L, mock(MultipartFile.class), auth, "192.0.2.20"));

        verify(storage).delete(storageKey);
        verifyNoInteractions(custody, audit);
    }

    @Test
    void preservesPersistenceFailureAndAttachesCleanupFailure() throws Exception {
        EvidenceRepository evidence = mock(EvidenceRepository.class);
        EvidenceCustodyEventRepository custody = mock(EvidenceCustodyEventRepository.class);
        IncidentRepository incidents = mock(IncidentRepository.class);
        UserRepository users = mock(UserRepository.class);
        AuditLogRepository audit = mock(AuditLogRepository.class);
        EvidenceStorageService storage = mock(EvidenceStorageService.class);

        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("analyst@example.test");
        doReturn(List.of(
            new SimpleGrantedAuthority("EVIDENCE_CREATE"),
            new SimpleGrantedAuthority("INCIDENTS_READ")
        )).when(auth).getAuthorities();

        User actor = mock(User.class);
        when(actor.getId()).thenReturn(42L);
        when(actor.getRoles()).thenReturn(java.util.Set.of());
        when(users.findByEmailIgnoreCase("analyst@example.test")).thenReturn(Optional.of(actor));
        when(incidents.findById(700L)).thenReturn(Optional.of(mock(Incident.class)));

        String storageKey = "00000000-0000-0000-0000-000000000002";
        when(storage.store(any(MultipartFile.class))).thenReturn(
            new EvidenceStorageService.StoredEvidence(
                storageKey, "evidence.pdf", "application/pdf", 12L, "b".repeat(64)));
        when(evidence.saveAndFlush(any(Evidence.class)))
            .thenThrow(new IllegalStateException("database unavailable"));
        doThrow(new IOException("disk cleanup failed")).when(storage).delete(storageKey);

        EvidenceService service = new EvidenceService(
            evidence, custody, incidents, users, audit, storage);

        IllegalStateException error = assertThrows(IllegalStateException.class,
            () -> service.upload(700L, mock(MultipartFile.class), auth, "192.0.2.21"));

        assertEquals("database unavailable", error.getMessage());
        assertEquals(1, error.getSuppressed().length);
        assertInstanceOf(IOException.class, error.getSuppressed()[0]);
    }
}
