package com.databreach360.security;

import com.databreach360.auth.service.EvidenceStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class EvidenceStorageServiceTest {
    @TempDir Path temp;

    private EvidenceStorageService storage() throws Exception {
        return new EvidenceStorageService(temp.toString());
    }

    @Test
    void storesPdfAndCalculatesSha256() throws Exception {
        byte[] pdf = "%PDF-1.7 test document".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        var stored = storage().store(new MockMultipartFile("file","proof.pdf","application/pdf",pdf));
        assertEquals(pdf.length,stored.sizeBytes());
        assertEquals(64,stored.sha256().length());
        assertTrue(storage().load(stored.storageKey()).exists());
        assertTrue(storage().verify(stored.storageKey(),stored.sha256()));
    }

    @Test
    void rejectsContentTypeSpoofing() throws Exception {
        var file = new MockMultipartFile("file","fake.pdf","application/pdf",
            "not a pdf".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        assertThrows(IllegalArgumentException.class,() -> storage().store(file));
    }

    @Test
    void rejectsUnsupportedMediaType() throws Exception {
        var file = new MockMultipartFile("file","payload.exe","application/octet-stream",new byte[]{1,2,3});
        assertThrows(IllegalArgumentException.class,() -> storage().store(file));
    }

    @Test
    void rejectsNullBytesInText() throws Exception {
        var file = new MockMultipartFile("file","notes.txt","text/plain",new byte[]{'a',0,'b'});
        assertThrows(IllegalArgumentException.class,() -> storage().store(file));
    }

    @Test
    void detectsTampering() throws Exception {
        var service=storage();
        byte[] pdf="%PDF-1.4 original".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        var stored=service.store(new MockMultipartFile("file","proof.pdf","application/pdf",pdf));
        Path file=temp.resolve(stored.storageKey());
        java.nio.file.Files.writeString(file,"tampered");
        assertFalse(service.verify(stored.storageKey(),stored.sha256()));
    }
}
