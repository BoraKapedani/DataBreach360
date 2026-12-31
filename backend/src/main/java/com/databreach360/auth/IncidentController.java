package com.databreach360.auth;

import com.databreach360.auth.dto.*;
import com.databreach360.auth.service.IncidentService;
import com.databreach360.domain.enums.IncidentStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentController {
    private final IncidentService service;
    public IncidentController(IncidentService service) { this.service = service; }

    @GetMapping
    public Page<IncidentSummary> list(Authentication auth,
        @RequestParam(required = false) Long clientId,
        @RequestParam(required = false) IncidentStatus status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
        return service.list(auth, clientId, status, page, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IncidentSummary create(@Valid @RequestBody CreateIncidentRequest request,
        Authentication auth, HttpServletRequest http) {
        return service.create(request, auth, http.getRemoteAddr());
    }

    @PatchMapping("/{id}")
    public IncidentSummary update(@PathVariable Long id,
        @Valid @RequestBody UpdateIncidentRequest request,
        Authentication auth, HttpServletRequest http) {
        return service.update(id, request, auth, http.getRemoteAddr());
    }

    @PatchMapping("/{id}/status")
    public IncidentSummary changeStatus(@PathVariable Long id,
        @Valid @RequestBody ChangeIncidentStatusRequest request,
        Authentication auth, HttpServletRequest http) {
        return service.changeStatus(id, request, auth, http.getRemoteAddr());
    }

    @GetMapping("/{id}/history")
    public List<IncidentHistorySummary> history(@PathVariable Long id, Authentication auth) {
        return service.history(id, auth);
    }
}
