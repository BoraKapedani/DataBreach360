package com.databreach360.auth;

import com.databreach360.auth.dto.*;
import com.databreach360.auth.service.EvidenceService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class EvidenceController {
    private final EvidenceService service;
    public EvidenceController(EvidenceService service) { this.service=service; }

    @PostMapping("/incidents/{incidentId}/evidence")
    @ResponseStatus(HttpStatus.CREATED)
    public EvidenceSummary upload(@PathVariable Long incidentId,
        @RequestParam("file") MultipartFile file, Authentication auth, HttpServletRequest request) {
        return service.upload(incidentId,file,auth,request.getRemoteAddr());
    }

    @GetMapping("/incidents/{incidentId}/evidence")
    public List<EvidenceSummary> list(@PathVariable Long incidentId, Authentication auth) {
        return service.list(incidentId,auth);
    }

    @GetMapping("/evidence/{evidenceId}/download")
    public ResponseEntity<Resource> download(@PathVariable Long evidenceId, Authentication auth) {
        return service.download(evidenceId,auth);
    }

    @GetMapping("/evidence/{evidenceId}/custody")
    public List<EvidenceCustodySummary> history(@PathVariable Long evidenceId, Authentication auth) {
        return service.history(evidenceId,auth);
    }

    @PostMapping("/evidence/{evidenceId}/verify")
    public HashVerificationResponse verify(@PathVariable Long evidenceId, Authentication auth,
                                           HttpServletRequest request) {
        return new HashVerificationResponse(evidenceId,
            service.verify(evidenceId,auth,request.getRemoteAddr()));
    }

    public record HashVerificationResponse(Long evidenceId, boolean integrityValid) {}
}
