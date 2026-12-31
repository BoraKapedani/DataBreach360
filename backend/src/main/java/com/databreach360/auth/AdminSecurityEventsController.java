package com.databreach360.auth;

import com.databreach360.auth.dto.AuthenticationEventResponse;
import com.databreach360.repository.AuthenticationEventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/security/authentication-events")
@PreAuthorize("hasAuthority('AUDIT_LOGS_READ')")
public class AdminSecurityEventsController {
    private final AuthenticationEventRepository events;
    public AdminSecurityEventsController(AuthenticationEventRepository events) { this.events = events; }

    @GetMapping
    public Map<String, Object> listEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Page<AuthenticationEventResponse> result = events
            .findAll(PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "occurredAt")))
            .map(AuthenticationEventResponse::from);

        return Map.of(
            "items", result.getContent(),
            "page", result.getNumber(),
            "size", result.getSize(),
            "totalElements", result.getTotalElements(),
            "totalPages", result.getTotalPages()
        );
    }
}
