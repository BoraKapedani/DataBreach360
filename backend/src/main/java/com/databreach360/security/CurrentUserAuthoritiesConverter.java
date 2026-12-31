package com.databreach360.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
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
        final UserDetails currentUser;
        try {
            currentUser = userDetailsService.loadUserByUsername(jwt.getSubject());
        } catch (UsernameNotFoundException ex) {
            throw new JwtException("The account associated with this token no longer exists.", ex);
        }
        if (!currentUser.isEnabled()) {
            throw new JwtException("The account is disabled.");
        }
        return currentUser.getAuthorities().stream()
            .map(authority -> (GrantedAuthority) authority)
            .toList();
    }
}
