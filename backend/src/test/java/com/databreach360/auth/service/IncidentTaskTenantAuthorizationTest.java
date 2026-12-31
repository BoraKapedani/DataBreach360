package com.databreach360.auth.service;

import com.databreach360.domain.entity.*;
import com.databreach360.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class IncidentTaskTenantAuthorizationTest {
    private IncidentRepository incidents;
    private IncidentTaskRepository tasks;
    private IncidentTaskCommentRepository comments;
    private UserRepository users;
    private IncidentHistoryRepository history;
    private AuditLogRepository audit;
    private IncidentTaskService service;
    private Authentication auth;

    @BeforeEach
    void setUp() {
        incidents = mock(IncidentRepository.class);
        tasks = mock(IncidentTaskRepository.class);
        comments = mock(IncidentTaskCommentRepository.class);
        users = mock(UserRepository.class);
        history = mock(IncidentHistoryRepository.class);
        audit = mock(AuditLogRepository.class);
        service = new IncidentTaskService(incidents, tasks, comments, users, history, audit);

        auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("client.rep@example.test");
        doReturn(List.of(
            new SimpleGrantedAuthority("TASKS_READ"),
            new SimpleGrantedAuthority("TASKS_UPDATE")
        )).when(auth).getAuthorities();

        User actor = mock(User.class);
        Client client = mock(Client.class);
        Role role = mock(Role.class);
        when(client.getId()).thenReturn(10L);
        when(role.getCode()).thenReturn("CLIENT_REPRESENTATIVE");
        when(actor.getClient()).thenReturn(client);
        when(actor.getRoles()).thenReturn(Set.of(role));
        when(users.findByEmailIgnoreCase("client.rep@example.test")).thenReturn(Optional.of(actor));

        IncidentTask task = mock(IncidentTask.class);
        when(task.getId()).thenReturn(90L);
        when(task.getIncidentId()).thenReturn(700L);
        when(tasks.findById(90L)).thenReturn(Optional.of(task));
        when(incidents.findByIdAndClientId(700L, 10L)).thenReturn(Optional.empty());
    }

    @Test
    void clientRepresentativeCannotReadCommentsForAnotherClientsTask() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.comments(90L, auth));

        assertEquals(404, error.getStatusCode().value());
        verify(incidents).findByIdAndClientId(700L, 10L);
        verifyNoInteractions(comments);
    }

    @Test
    void clientRepresentativeCannotAddCommentToAnotherClientsTask() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.comment(90L, new com.databreach360.auth.dto.CreateTaskCommentRequest("Sensitive note"), auth, "192.0.2.30"));

        assertEquals(404, error.getStatusCode().value());
        verify(incidents).findByIdAndClientId(700L, 10L);
        verifyNoInteractions(comments, audit);
    }

    @Test
    void taskListingRequiresPermissionBeforeDatabaseAccess() {
        doReturn(List.of(new SimpleGrantedAuthority("INCIDENTS_READ")))
            .when(auth).getAuthorities();

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.list(700L, auth));

        assertEquals(403, error.getStatusCode().value());
        verifyNoInteractions(users, incidents, tasks);
    }
}
