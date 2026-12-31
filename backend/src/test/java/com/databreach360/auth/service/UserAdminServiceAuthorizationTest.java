package com.databreach360.auth.service;

import com.databreach360.auth.dto.CreateUserRequest;
import com.databreach360.repository.ClientRepository;
import com.databreach360.repository.RoleRepository;
import com.databreach360.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserAdminServiceAuthorizationTest {

    @Test
    void clientRepresentativeCannotBeCombinedWithInternalPlatformRoles() {
        UserRepository users = mock(UserRepository.class);
        RoleRepository roles = mock(RoleRepository.class);
        ClientRepository clients = mock(ClientRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        UserAdminService service = new UserAdminService(users, roles, clients, encoder);

        Authentication actor = mock(Authentication.class);
        doReturn(List.of(new SimpleGrantedAuthority("ROLE_SYSTEM_ADMINISTRATOR")))
            .when(actor).getAuthorities();
        when(users.existsByEmailIgnoreCase("external@example.test")).thenReturn(false);

        CreateUserRequest request = new CreateUserRequest(
            "External Contact",
            "external@example.test",
            "A-Long-Development-Password-123",
            Set.of("CLIENT_REPRESENTATIVE", "INCIDENT_MANAGER"),
            42L
        );

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.createUser(request, actor));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(roles, clients, encoder);
        verify(users, never()).save(any());
    }
}
