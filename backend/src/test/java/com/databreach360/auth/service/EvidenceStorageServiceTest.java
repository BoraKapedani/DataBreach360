package com.databreach360.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import static org.junit.jupiter.api.Assertions.*;

class EvidenceStorageServiceTest {
    @TempDir Path tempDir;
    private EvidenceStorageService storage;

    @BeforeEach
    void setUp() throws Exception {
        storage = new EvidenceStorageService(tempDir.toString());
    }

    @Test
    void storesEvidenceAndCalculatesSha256() throws Exception {
        byte[] content = "%PDF-1.7\nEvidence".getBytes();
        MockMultipartFile file = new MockMultipartFile(
            "file", "incident.pdf", "application/pdf", content);

        EvidenceStorageService.StoredEvidence stored = storage.store(file);
        String expected = java.util.HexFormat.of().formatHex(
            MessageDigest.getInstance("SHA-256").digest(content));

        assertEquals(expected, stored.sha256());
        assertEquals(content.length, stored.sizeBytes());
        assertTrue(storage.verify(stored.storageKey(), expected));
        assertArrayEquals(content, Files.readAllBytes(tempDir.resolve(stored.storageKey())));
    }

    @Test
    void rejectsContentTypeSpoofing() {
        MockMultipartFile file = new MockMultipartFile(
            "file", "fake.pdf", "application/pdf", "not a PDF".getBytes());

        assertThrows(IllegalArgumentException.class, () -> storage.store(file));
    }

    @Test
    void rejectsUnsupportedMediaTypes() {
        MockMultipartFile file = new MockMultipartFile(
            "file", "script.exe", "application/octet-stream", new byte[]{1,2,3});

        assertThrows(IllegalArgumentException.class, () -> storage.store(file));
    }

    @Test
    void detectsTamperedEvidence() throws Exception {
        byte[] content = "%PDF-1.7\nOriginal".getBytes();
        var stored = storage.store(new MockMultipartFile(
            "file", "original.pdf", "application/pdf", content));
        Files.write(tempDir.resolve(stored.storageKey()), "%PDF-1.7\nChanged".getBytes());

        assertFalse(storage.verify(stored.storageKey(), stored.sha256()));
    }
}
