package com.databreach360.auth.service;

import com.databreach360.auth.dto.*;
import com.databreach360.domain.entity.*;
import com.databreach360.repository.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.util.List;

@Service
public class EvidenceService {
    private final EvidenceRepository evidence;
    private final EvidenceCustodyEventRepository custody;
    private final IncidentRepository incidents;
    private final UserRepository users;
    private final AuditLogRepository audit;
    private final EvidenceStorageService storage;

    public EvidenceService(EvidenceRepository evidence, EvidenceCustodyEventRepository custody,
        IncidentRepository incidents, UserRepository users, AuditLogRepository audit,
        EvidenceStorageService storage) {
        this.evidence=evidence; this.custody=custody; this.incidents=incidents;
        this.users=users; this.audit=audit; this.storage=storage;
    }

    private User actor(Authentication auth) {
        return users.findByEmailIgnoreCase(auth.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
    private boolean allowed(Authentication auth, String permission) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(permission));
    }
    private Incident incident(Long id, User user) {
        if (user.getRoles().stream().anyMatch(r -> r.getCode().equals("CLIENT_REPRESENTATIVE"))) {
            if (user.getClient()==null) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            return incidents.findByIdAndClientId(id,user.getClient().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        }
        return incidents.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    private Evidence evidence(Long id, User user) {
        Evidence e=evidence.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        incident(e.getIncidentId(),user);
        return e;
    }

    @Transactional
    public EvidenceSummary upload(Long incidentId, MultipartFile file, Authentication auth, String ip) {
        if (!allowed(auth,"EVIDENCE_CREATE") || !allowed(auth,"INCIDENTS_READ"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User user=actor(auth);
        incident(incidentId,user);
        EvidenceStorageService.StoredEvidence stored;
        try { stored=storage.store(file); }
        catch (IllegalArgumentException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,ex.getMessage()); }
        catch (IOException ex) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Evidence storage failed."); }
        try {
            Evidence saved=evidence.saveAndFlush(new Evidence(incidentId,stored.fileName(),stored.mediaType(),
                stored.sizeBytes(),stored.sha256(),stored.storageKey(),user.getId()));
            custody.saveAndFlush(new EvidenceCustodyEvent(saved.getId(),user.getId(),"UPLOADED",
                "SHA-256: "+stored.sha256()+"; bytes: "+stored.sizeBytes()));
            audit.saveAndFlush(new AuditLog(user.getId(),"EVIDENCE_UPLOADED","EVIDENCE",
                saved.getId().toString(),"Evidence uploaded for incident "+incidentId,ip));
            return EvidenceSummary.from(saved);
        } catch (RuntimeException ex) {
            try {
                storage.delete(stored.storageKey());
            } catch (IOException cleanupError) {
                ex.addSuppressed(cleanupError);
            }
            throw ex;
        }
    }

    @Transactional(readOnly=true)
    public List<EvidenceSummary> list(Long incidentId, Authentication auth) {
        if (!allowed(auth,"EVIDENCE_READ") || !allowed(auth,"INCIDENTS_READ"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User user=actor(auth); incident(incidentId,user);
        return evidence.findAllByIncidentIdOrderByRecordedAtDesc(incidentId)
            .stream().map(EvidenceSummary::from).toList();
    }

    @Transactional(readOnly=true)
    public ResponseEntity<Resource> download(Long evidenceId, Authentication auth) {
        if (!allowed(auth,"EVIDENCE_READ") || !allowed(auth,"INCIDENTS_READ"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User user=actor(auth);
        Evidence item=evidence(evidenceId,user);
        try {
            Resource resource=storage.load(item.getStorageKey());
            ContentDisposition disposition=ContentDisposition.attachment()
                .filename(item.getFileName(), java.nio.charset.StandardCharsets.UTF_8).build();
            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(item.getMediaType()))
                .contentLength(item.getFileSizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION,disposition.toString())
                .header("X-Content-Type-Options","nosniff")
                .cacheControl(CacheControl.noStore())
                .body(resource);
        } catch (IOException | IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Evidence file is unavailable.");
        }
    }

    @Transactional(readOnly=true)
    public List<EvidenceCustodySummary> history(Long evidenceId, Authentication auth) {
        if (!allowed(auth,"EVIDENCE_READ") || !allowed(auth,"CHAIN_OF_CUSTODY_MANAGE"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User user=actor(auth); evidence(evidenceId,user);
        return custody.findAllByEvidenceIdOrderByOccurredAtAsc(evidenceId)
            .stream().map(EvidenceCustodySummary::from).toList();
    }

    @Transactional
    public boolean verify(Long evidenceId, Authentication auth, String ip) {
        if (!allowed(auth,"EVIDENCE_VERIFY_HASH") || !allowed(auth,"EVIDENCE_READ"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User user=actor(auth); Evidence item=evidence(evidenceId,user);
        boolean valid;
        try { valid=storage.verify(item.getStorageKey(),item.getSha256()); }
        catch (IOException ex) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Evidence verification failed."); }
        custody.save(new EvidenceCustodyEvent(item.getId(),user.getId(),
            valid?"HASH_VERIFIED":"HASH_MISMATCH", "Expected SHA-256: "+item.getSha256()));
        audit.save(new AuditLog(user.getId(),valid?"EVIDENCE_HASH_VERIFIED":"EVIDENCE_HASH_MISMATCH",
            "EVIDENCE",item.getId().toString(),"SHA-256 verification result: "+valid,ip));
        return valid;
    }
}
