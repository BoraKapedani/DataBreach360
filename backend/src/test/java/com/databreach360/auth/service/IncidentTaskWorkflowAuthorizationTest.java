package com.databreach360.auth.service;

import com.databreach360.auth.dto.UpdateIncidentTaskRequest;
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

class IncidentTaskWorkflowAuthorizationTest {
    private IncidentRepository incidents;
    private IncidentTaskRepository tasks;
    private IncidentTaskCommentRepository comments;
    private UserRepository users;
    private IncidentHistoryRepository history;
    private AuditLogRepository audit;
    private IncidentTaskService service;
    private Authentication auth;
    private User actor;
    private IncidentTask task;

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
        when(auth.getName()).thenReturn("analyst@example.test");
        doReturn(List.of(new SimpleGrantedAuthority("TASKS_UPDATE")))
            .when(auth).getAuthorities();

        actor = mock(User.class);
        when(actor.getId()).thenReturn(12L);
        when(actor.getRoles()).thenReturn(Set.of());
        when(users.findByEmailIgnoreCase("analyst@example.test")).thenReturn(Optional.of(actor));

        Incident incident = mock(Incident.class);
        when(incidents.findById(700L)).thenReturn(Optional.of(incident));

        task = mock(IncidentTask.class);
        when(task.getId()).thenReturn(90L);
        when(task.getIncidentId()).thenReturn(700L);
        when(task.getStatus()).thenReturn("COMPLETED");
        when(task.getAssignedToUserId()).thenReturn(12L);
        when(task.getTitle()).thenReturn("Review indicators");
        when(tasks.findById(90L)).thenReturn(Optional.of(task));
    }

    @Test
    void completedTaskCannotBeReopened() {
        UpdateIncidentTaskRequest request =
            new UpdateIncidentTaskRequest("Review indicators", "Updated", "IN_PROGRESS", 12L, null);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.update(90L, request, auth, "192.0.2.40"));

        assertEquals(409, error.getStatusCode().value());
        verify(task, never()).changeStatus(anyString());
        verifyNoInteractions(history, audit);
    }

    @Test
    void assignedUserCannotReassignTaskWithoutManagePermission() {
        when(task.getStatus()).thenReturn("OPEN");
        when(task.getAssignedToUserId()).thenReturn(12L);
        UpdateIncidentTaskRequest request =
            new UpdateIncidentTaskRequest("Review indicators", "Updated", "IN_PROGRESS", 99L, null);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.update(90L, request, auth, "192.0.2.41"));

        assertEquals(403, error.getStatusCode().value());
        verify(task, never()).assign(any());
        verifyNoInteractions(history, audit);
    }

    @Test
    void userWhoIsNotAssignedCannotUpdateTask() {
        when(task.getStatus()).thenReturn("OPEN");
        when(task.getAssignedToUserId()).thenReturn(99L);
        UpdateIncidentTaskRequest request =
            new UpdateIncidentTaskRequest("Review indicators", "Updated", "IN_PROGRESS", 99L, null);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.update(90L, request, auth, "192.0.2.42"));

        assertEquals(403, error.getStatusCode().value());
        verify(task, never()).update(anyString(), any(), any());
        verifyNoInteractions(history, audit);
    }
}
