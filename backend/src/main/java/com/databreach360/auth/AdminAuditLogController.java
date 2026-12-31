package com.databreach360.auth;

import com.databreach360.auth.dto.AuditLogResponse;
import com.databreach360.auth.service.AuditLogQueryService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/security/audit-logs")
@PreAuthorize("hasAuthority('AUDIT_LOGS_READ')")
public class AdminAuditLogController {
    private final AuditLogQueryService auditLogs;

    public AdminAuditLogController(AuditLogQueryService auditLogs) {
        this.auditLogs = auditLogs;
    }

    @GetMapping
    public Map<String, Object> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size,
            Authentication authentication) {
        Page<AuditLogResponse> result = auditLogs.list(authentication, page, size);
        return Map.of(
            "items", result.getContent(),
            "page", result.getNumber(),
            "size", result.getSize(),
            "totalElements", result.getTotalElements(),
            "totalPages", result.getTotalPages()
        );
    }
}
