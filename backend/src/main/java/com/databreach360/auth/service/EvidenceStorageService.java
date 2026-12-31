package com.databreach360.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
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
        byte[] bytes = file.getBytes();
        validateSignature(type, bytes);
        String original = Paths.get(file.getOriginalFilename() == null ? "evidence" :
            file.getOriginalFilename()).getFileName().toString().replaceAll("[^A-Za-z0-9._ -]", "_");
        if (original.isBlank() || original.length() > 180) original = "evidence";
        String key = UUID.randomUUID().toString();
        Path target = resolveKey(key);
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

    private void validateSignature(String type, byte[] bytes) {
        boolean valid = switch (type) {
            case "application/pdf" -> startsWith(bytes, new byte[]{0x25,0x50,0x44,0x46,0x2d});
            case "image/jpeg" -> startsWith(bytes, new byte[]{(byte)0xff,(byte)0xd8,(byte)0xff});
            case "image/png" -> startsWith(bytes, new byte[]{(byte)0x89,0x50,0x4e,0x47,0x0d,0x0a,0x1a,0x0a});
            case "application/vnd.tcpdump.pcap" ->
                startsWith(bytes,new byte[]{(byte)0xd4,(byte)0xc3,(byte)0xb2,(byte)0xa1}) ||
                startsWith(bytes,new byte[]{(byte)0xa1,(byte)0xb2,(byte)0xc3,(byte)0xd4}) ||
                startsWith(bytes,new byte[]{0x4d,0x3c,(byte)0xb2,(byte)0xa1}) ||
                startsWith(bytes,new byte[]{(byte)0xa1,(byte)0xb2,0x3c,0x4d}) ||
                startsWith(bytes,new byte[]{0x0a,0x0d,0x0d,0x0a});
            case "text/plain", "text/csv", "application/json" -> validUtf8Text(bytes);
            default -> false;
        };
        if (!valid) throw new IllegalArgumentException("File content does not match the declared media type.");
    }

    private boolean startsWith(byte[] bytes, byte[] signature) {
        if (bytes.length < signature.length) return false;
        for (int i=0;i<signature.length;i++) if (bytes[i] != signature[i]) return false;
        return true;
    }

    private boolean validUtf8Text(byte[] bytes) {
        for (byte value : bytes) if (value == 0) return false;
        try {
            StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes));
            return true;
        } catch (CharacterCodingException ex) {
            return false;
        }
    }

    private Path resolveKey(String storageKey) {
        if (storageKey == null || !storageKey.matches("[0-9a-fA-F-]{36}"))
            throw new IllegalArgumentException("Invalid evidence storage key.");
        Path file = root.resolve(storageKey).normalize();
        if (!file.getParent().equals(root)) throw new IllegalArgumentException("Invalid evidence storage path.");
        return file;
    }

    public Resource load(String storageKey) throws IOException {
        Path file = resolveKey(storageKey);
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS))
            throw new NoSuchFileException("Evidence file is unavailable.");
        return new FileSystemResource(file);
    }

    public void delete(String storageKey) throws IOException {
        Files.deleteIfExists(resolveKey(storageKey));
    }

    public boolean verify(String storageKey, String expectedHash) throws IOException {
        Path file = resolveKey(storageKey);
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) return false;
        try {
            byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
                .digest(Files.readAllBytes(file));
            return java.security.MessageDigest.isEqual(
                digest, java.util.HexFormat.of().parseHex(expectedHash));
        } catch (java.security.NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable.", ex);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    public record StoredEvidence(String storageKey, String fileName, String mediaType,
                                 long sizeBytes, String sha256) {}
}
