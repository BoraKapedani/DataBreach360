package com.databreach360.auth.service;

import com.databreach360.auth.dto.AuditLogResponse;
import com.databreach360.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class AuditLogQueryService {
    private final AuditLogRepository auditLogs;

    public AuditLogQueryService(AuditLogRepository auditLogs) {
        this.auditLogs = auditLogs;
    }

    @Transactional(readOnly = true)
    public Page<AuditLogResponse> list(Authentication authentication, int page, int size) {
        boolean permitted = authentication != null && authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("AUDIT_LOGS_READ"));
        if (!permitted) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if (page < 0 || size < 1 || size > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination.");
        return auditLogs.findAllByOrderByOccurredAtDesc(
            PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "occurredAt")))
            .map(AuditLogResponse::from);
    }
}
