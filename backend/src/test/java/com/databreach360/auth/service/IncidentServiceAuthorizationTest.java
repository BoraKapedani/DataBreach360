package com.databreach360.auth.service;

import com.databreach360.domain.entity.Client;
import com.databreach360.domain.entity.Role;
import com.databreach360.domain.entity.User;
import com.databreach360.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class IncidentServiceAuthorizationTest {
    private IncidentRepository incidents;
    private UserRepository users;
    private IncidentService service;
    private Authentication authentication;
    private User user;
    private Client client;

    @BeforeEach
    void setUp() {
        incidents = mock(IncidentRepository.class);
        IncidentHistoryRepository history = mock(IncidentHistoryRepository.class);
        users = mock(UserRepository.class);
        ClientRepository clients = mock(ClientRepository.class);
        AuditLogRepository audit = mock(AuditLogRepository.class);
        service = new IncidentService(incidents, history, users, clients, audit);

        authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("representative@example.test");
        user = mock(User.class);
        client = mock(Client.class);
        when(client.getId()).thenReturn(42L);
        when(user.getClient()).thenReturn(client);
        when(users.findByEmailIgnoreCase("representative@example.test")).thenReturn(Optional.of(user));
        when(user.getRoles()).thenReturn(Set.of(new Role("CLIENT_REPRESENTATIVE", "Client Representative", "")));
    }

    @Test
    void clientRepresentativeCanOnlyListOwnClientIncidents() {
        when(authentication.getAuthorities()).thenReturn(
            List.<GrantedAuthority>of(new SimpleGrantedAuthority("CLIENT_INCIDENTS_READ")));
        when(incidents.findAllByClientId(eq(42L), any(Pageable.class))).thenReturn(Page.empty());

        Page<?> result = service.list(authentication, null, null, 0, 20);

        assertTrue(result.isEmpty());
        verify(incidents).findAllByClientId(eq(42L), any(Pageable.class));
        verify(incidents, never()).findAll(any(Pageable.class));
    }

    @Test
    void clientRepresentativeCannotRequestAnotherClientsIncidents() {
        when(authentication.getAuthorities()).thenReturn(
            List.of(new SimpleGrantedAuthority("CLIENT_INCIDENTS_READ")));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.list(authentication, 99L, null, 0, 20));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verifyNoInteractions(incidents);
    }

    @Test
    void clientRepresentativeMustHaveClientIncidentReadPermission() {
        when(authentication.getAuthorities()).thenReturn(List.of());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.list(authentication, null, null, 0, 20));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verifyNoInteractions(incidents);
    }

    @Test
    void internalUserMustHaveIncidentReadPermission() {
        when(user.getRoles()).thenReturn(Set.of(new Role("SECURITY_ANALYST", "Security Analyst", "")));
        when(authentication.getAuthorities()).thenReturn(List.of());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.list(authentication, null, null, 0, 20));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verifyNoInteractions(incidents);
    }
}
