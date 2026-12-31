package com.databreach360.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class EvidenceStorageServiceTest {
    @TempDir
    Path tempDir;

    private EvidenceStorageService storage;

    @BeforeEach
    void setUp() throws IOException {
        storage = new EvidenceStorageService(tempDir.resolve("evidence").toString());
    }

    @Test
    void storesPdfWithSha256AndVerifiesItsIntegrity() throws Exception {
        byte[] bytes = "%PDF-1.7\nEvidence fixture\n".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        MockMultipartFile upload = new MockMultipartFile(
            "file", "../../incident-evidence.pdf", "application/pdf", bytes);

        EvidenceStorageService.StoredEvidence saved = storage.store(upload);

        assertEquals("incident-evidence.pdf", saved.fileName());
        assertEquals(bytes.length, saved.sizeBytes());
        assertEquals(64, saved.sha256().length());
        assertTrue(storage.verify(saved.storageKey(), saved.sha256()));
        assertTrue(storage.load(saved.storageKey()).exists());
    }

    @Test
    void detectsFileTamperingAfterUpload() throws Exception {
        byte[] bytes = "%PDF-1.7\nOriginal\n".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        var saved = storage.store(new MockMultipartFile(
            "file", "evidence.pdf", "application/pdf", bytes));

        Files.writeString(tempDir.resolve("evidence").resolve(saved.storageKey()), "tampered");

        assertFalse(storage.verify(saved.storageKey(), saved.sha256()));
    }

    @Test
    void rejectsDeclaredMediaTypeWhenFileSignatureDoesNotMatch() {
        MockMultipartFile upload = new MockMultipartFile(
            "file", "fake.pdf", "application/pdf", "not a PDF".getBytes());

        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () -> storage.store(upload));

        assertTrue(error.getMessage().contains("does not match"));
    }

    @Test
    void rejectsEmptyFilesAndUnsupportedMediaTypes() {
        MockMultipartFile empty = new MockMultipartFile(
            "file", "empty.pdf", "application/pdf", new byte[0]);
        MockMultipartFile unsupported = new MockMultipartFile(
            "file", "payload.exe", "application/octet-stream", new byte[]{1, 2, 3});

        assertThrows(IllegalArgumentException.class, () -> storage.store(empty));
        assertThrows(IllegalArgumentException.class, () -> storage.store(unsupported));
    }

    @Test
    void rejectsInvalidStorageKeysAndDoesNotExposePaths() {
        assertThrows(IllegalArgumentException.class, () -> storage.load("../outside"));
        assertThrows(IllegalArgumentException.class, () -> storage.verify("../outside", "0".repeat(64)));
    }
}
