package com.databreach360.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
public class CurrentUserAuthoritiesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
    private final DatabaseUserDetailsService userDetailsService;

    public CurrentUserAuthoritiesConverter(DatabaseUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        UserDetails currentUser = userDetailsService.loadUserByUsername(jwt.getSubject());
        if (!currentUser.isEnabled()) {
            throw new JwtException("The account is disabled.");
        }
        return currentUser.getAuthorities().stream()
            .map(authority -> (GrantedAuthority) authority)
            .toList();
    }
}
