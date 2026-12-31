package com.databreach360.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class EvidenceStorageService {
    private static final long MAX_BYTES = 25L * 1024 * 1024;
    private static final Set<String> ALLOWED_TYPES = Set.of(
        "application/pdf", "image/jpeg", "image/png", "text/plain", "text/csv",
        "application/json", "application/vnd.tcpdump.pcap"
    );
    private final Path root;

    public EvidenceStorageService(@Value("${app.evidence.storage-path:./var/evidence}") String storagePath)
            throws IOException {
        this.root = Paths.get(storagePath).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public StoredEvidence store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Evidence file is empty.");
        if (file.getSize() > MAX_BYTES) throw new IllegalArgumentException("Evidence file exceeds 25 MB.");
        String type = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        if (!ALLOWED_TYPES.contains(type)) throw new IllegalArgumentException("Unsupported evidence media type.");
        String original = Paths.get(file.getOriginalFilename() == null ? "evidence" :
            file.getOriginalFilename()).getFileName().toString().replaceAll("[^A-Za-z0-9._ -]", "_");
        if (original.isBlank() || original.length() > 180) original = "evidence";
        String key = UUID.randomUUID().toString();
        Path target = root.resolve(key).normalize();
        if (!target.getParent().equals(root)) throw new IllegalStateException("Invalid storage path.");
        byte[] bytes = file.getBytes();
        String hash;
        try {
            hash = java.util.HexFormat.of().formatHex(
                java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (java.security.NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable.", ex);
        }
        Files.write(target, bytes, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        return new StoredEvidence(key, original, type, bytes.length, hash);
    }

    public boolean verify(String storageKey, String expectedHash) throws IOException {
        Path file = root.resolve(storageKey).normalize();
        if (!file.getParent().equals(root) || !Files.isRegularFile(file)) return false;
        try {
            byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
                .digest(Files.readAllBytes(file));
            return java.security.MessageDigest.isEqual(
                digest, java.util.HexFormat.of().parseHex(expectedHash));
        } catch (java.security.NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable.", ex);
        }
    }

    public record StoredEvidence(String storageKey, String fileName, String mediaType,
                                 long sizeBytes, String sha256) {}
}
