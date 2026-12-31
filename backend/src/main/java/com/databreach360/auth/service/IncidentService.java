package com.databreach360.auth.service;

import com.databreach360.auth.dto.*;
import com.databreach360.domain.entity.*;
import com.databreach360.domain.enums.IncidentStatus;
import com.databreach360.repository.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class IncidentService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Map<IncidentStatus, Set<IncidentStatus>> ALLOWED_TRANSITIONS = Map.of(
        IncidentStatus.NEW, Set.of(IncidentStatus.TRIAGED),
        IncidentStatus.TRIAGED, Set.of(IncidentStatus.INVESTIGATING),
        IncidentStatus.INVESTIGATING, Set.of(IncidentStatus.CONTAINMENT),
        IncidentStatus.CONTAINMENT, Set.of(IncidentStatus.INVESTIGATING, IncidentStatus.ERADICATION),
        IncidentStatus.ERADICATION, Set.of(IncidentStatus.RECOVERY),
        IncidentStatus.RECOVERY, Set.of(IncidentStatus.CLOSED),
        IncidentStatus.CLOSED, Set.of()
    );

    private final IncidentRepository incidents;
    private final IncidentHistoryRepository history;
    private final UserRepository users;
    private final ClientRepository clients;
    private final AuditLogRepository auditLogs;

    public IncidentService(IncidentRepository incidents, IncidentHistoryRepository history,
            UserRepository users, ClientRepository clients, AuditLogRepository auditLogs) {
        this.incidents = incidents; this.history = history; this.users = users;
        this.clients = clients; this.auditLogs = auditLogs;
    }

    private User actor(Authentication authentication) {
        return users.findByEmailIgnoreCase(authentication.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account not found."));
    }

    private boolean hasRole(User user, String code) {
        return user.getRoles().stream().anyMatch(role -> role.getCode().equals(code));
    }

    private boolean hasAuthority(Authentication auth, String authority) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(authority));
    }

    private Incident scopedIncident(Long id, User actor) {
        if (hasRole(actor, "CLIENT_REPRESENTATIVE")) {
            if (actor.getClient() == null) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            return incidents.findByIdAndClientId(id, actor.getClient().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Incident not found."));
        }
        return incidents.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Incident not found."));
    }

    @Transactional(readOnly = true)
    public Page<IncidentSummary> list(Authentication authentication, Long clientId,
                                      IncidentStatus status, int page, int size) {
        if (page < 0 || size < 1 || size > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination.");
        User current = actor(authentication);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Incident> result;
        if (hasRole(current, "CLIENT_REPRESENTATIVE")) {
            if (current.getClient() == null || !hasAuthority(authentication, "CLIENT_INCIDENTS_READ"))
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            Long ownClientId = current.getClient().getId();
            if (clientId != null && !clientId.equals(ownClientId))
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            result = status == null
                ? incidents.findAllByClientId(ownClientId, pageable)
                : incidents.findAllByClientIdAndStatus(ownClientId, status, pageable);
        } else {
            if (!hasAuthority(authentication, "INCIDENTS_READ"))
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            if (clientId != null && status != null)
                result = incidents.findAllByClientIdAndStatus(clientId, status, pageable);
            else if (clientId != null) result = incidents.findAllByClientId(clientId, pageable);
            else if (status != null) result = incidents.findAllByStatus(status, pageable);
            else result = incidents.findAll(pageable);
        }
        return result.map(IncidentSummary::from);
    }

    @Transactional
    public IncidentSummary create(CreateIncidentRequest request, Authentication authentication, String ip) {
        if (!hasAuthority(authentication, "INCIDENTS_CREATE"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User current = actor(authentication);
        Client client = clients.findByIdAndActiveTrue(request.clientId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client not found or inactive."));
        String ref;
        do { ref = "DB360-" + Long.toString(Math.abs(RANDOM.nextLong()), 36).toUpperCase(Locale.ROOT).substring(0, 10); }
        while (incidents.existsByReferenceCode(ref));
        Incident incident = incidents.save(new Incident(ref, request.title().trim(),
            request.description().trim(), request.severity(), client.getId(), current.getId()));
        history.save(new IncidentHistory(incident.getId(), current.getId(), "CREATED",
            null, incident.getStatus().name(), "Incident registered."));
        auditLogs.save(new AuditLog(current.getId(), "INCIDENT_CREATED", "INCIDENT",
            incident.getId().toString(), "Created " + ref, ip));
        return IncidentSummary.from(incident);
    }

    @Transactional
    public IncidentSummary update(Long id, UpdateIncidentRequest request,
                                  Authentication authentication, String ip) {
        if (!hasAuthority(authentication, "INCIDENTS_UPDATE"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User current = actor(authentication);
        Incident incident = scopedIncident(id, current);
        incident.updateDetails(request.title().trim(), request.description().trim(), request.severity());
        history.save(new IncidentHistory(id, current.getId(), "DETAILS_UPDATED",
            incident.getStatus().name(), incident.getStatus().name(), "Incident details and severity updated."));
        auditLogs.save(new AuditLog(current.getId(), "INCIDENT_UPDATED", "INCIDENT",
            id.toString(), "Updated " + incident.getReferenceCode(), ip));
        return IncidentSummary.from(incident);
    }

    @Transactional
    public IncidentSummary changeStatus(Long id, ChangeIncidentStatusRequest request,
                                        Authentication authentication, String ip) {
        if (!hasAuthority(authentication, "INCIDENTS_UPDATE"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        User current = actor(authentication);
        Incident incident = scopedIncident(id, current);
        IncidentStatus old = incident.getStatus();
        IncidentStatus next = request.status();
        if (!ALLOWED_TRANSITIONS.getOrDefault(old, Set.of()).contains(next))
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Invalid incident status transition: " + old + " -> " + next + ".");
        if (next == IncidentStatus.CLOSED && !hasAuthority(authentication, "INCIDENTS_CLOSE"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Closing incidents requires INCIDENTS_CLOSE.");
        incident.changeStatus(next);
        history.save(new IncidentHistory(id, current.getId(), "STATUS_CHANGED",
            old.name(), next.name(), "Status changed."));
        auditLogs.save(new AuditLog(current.getId(), "INCIDENT_STATUS_CHANGED", "INCIDENT",
            id.toString(), old + " -> " + next, ip));
        return IncidentSummary.from(incident);
    }

    @Transactional(readOnly = true)
    public List<IncidentHistorySummary> history(Long id, Authentication authentication) {
        User current = actor(authentication);
        boolean clientRepresentative = hasRole(current, "CLIENT_REPRESENTATIVE");
        if (clientRepresentative && !hasAuthority(authentication, "CLIENT_INCIDENT_UPDATES_READ"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if (!clientRepresentative && !hasAuthority(authentication, "INCIDENTS_READ"))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        Incident incident = scopedIncident(id, current);
        List<IncidentHistory> entries = clientRepresentative
            ? history.findAllByIncidentIdAndEventTypeInOrderByOccurredAtAsc(
                incident.getId(), List.of("CREATED", "STATUS_CHANGED"))
            : history.findAllByIncidentIdOrderByOccurredAtAsc(incident.getId());
        return entries.stream().map(IncidentHistorySummary::from).toList();
    }
}
