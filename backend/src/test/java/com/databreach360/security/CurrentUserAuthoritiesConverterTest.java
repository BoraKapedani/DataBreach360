package com.databreach360.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CurrentUserAuthoritiesConverterTest {
    private final DatabaseUserDetailsService userDetailsService = mock(DatabaseUserDetailsService.class);
    private final CurrentUserAuthoritiesConverter converter =
        new CurrentUserAuthoritiesConverter(userDetailsService);

    @Test
    void usesCurrentDatabaseAuthoritiesInsteadOfStaleTokenAuthorities() {
        UserDetails current = User.withUsername("analyst@example.test")
            .password("not-used")
            .authorities("ROLE_SECURITY_ANALYST", "INCIDENTS_READ")
            .build();
        when(userDetailsService.loadUserByUsername("analyst@example.test")).thenReturn(current);

        var result = converter.convert(jwt());

        assertEquals(List.of(
            new SimpleGrantedAuthority("ROLE_SECURITY_ANALYST"),
            new SimpleGrantedAuthority("INCIDENTS_READ")
        ), result.stream().toList());
        verify(userDetailsService).loadUserByUsername("analyst@example.test");
    }

    @Test
    void rejectsPreviouslyIssuedTokenWhenAccountHasBeenDisabled() {
        UserDetails disabled = User.withUsername("analyst@example.test")
            .password("not-used")
            .authorities("ROLE_SECURITY_ANALYST")
            .disabled(true)
            .build();
        when(userDetailsService.loadUserByUsername("analyst@example.test")).thenReturn(disabled);

        assertThrows(JwtException.class, () -> converter.convert(jwt()));
    }

    private Jwt jwt() {
        Instant now = Instant.now();
        return Jwt.withTokenValue("signed-token-placeholder")
            .header("alg", "HS256")
            .subject("analyst@example.test")
            .issuedAt(now)
            .expiresAt(now.plusSeconds(300))
            .claim("authorities", List.of("ROLE_SYSTEM_ADMINISTRATOR"))
            .build();
    }
}
