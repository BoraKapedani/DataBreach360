package com.databreach360.auth.service;

import com.databreach360.auth.dto.LoginRequest;
import com.databreach360.auth.dto.SessionResponse;
import com.databreach360.auth.dto.TokenResponse;
import com.databreach360.domain.entity.User;
import com.databreach360.repository.UserRepository;
import com.databreach360.security.JwtUserId;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final UserRepository users;
    private final AuthenticationAuditService audit;
    private final UserSessionService sessions;
    private final long expirationMinutes;

    public AuthService(AuthenticationManager authenticationManager, JwtEncoder jwtEncoder,
            UserRepository users, AuthenticationAuditService audit, UserSessionService sessions,
            @Value("${security.jwt.expiration-minutes:15}") long expirationMinutes) {
        this.authenticationManager = authenticationManager; this.jwtEncoder = jwtEncoder;
        this.users = users; this.audit = audit; this.sessions = sessions;
        this.expirationMinutes = expirationMinutes;
    }

    @Transactional
    public TokenResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String sourceIp = httpRequest.getRemoteAddr();
        String userAgent = httpRequest.getHeader("User-Agent");
        User candidate = users.findByEmailIgnoreCase(email).orElse(null);
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));
            User user = users.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
            audit.record(user.getId(), email, true, sourceIp, userAgent);
            Instant now = Instant.now();
            Instant expiresAt = now.plusSeconds(expirationMinutes * 60);
            String tokenId = UUID.randomUUID().toString();
            List<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).distinct().sorted().toList();
            JwtClaimsSet claims = JwtClaimsSet.builder().issuer("databreach360")
                .issuedAt(now).expiresAt(expiresAt).id(tokenId).subject(user.getEmail())
                .claim("uid", user.getId()).claim("name", user.getFullName())
                .claim("authorities", authorities).build();
            String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
            sessions.register(user.getId(), tokenId, now, expiresAt, sourceIp, userAgent);
            List<String> roles = authorities.stream().filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5)).toList();
            List<String> permissions = authorities.stream().filter(a -> !a.startsWith("ROLE_")).toList();
            return new TokenResponse(token, "Bearer", expiresAt, user.getFullName(),
                user.getEmail(), roles, permissions);
        } catch (AuthenticationException ex) {
            audit.record(candidate == null ? null : candidate.getId(), email, false, sourceIp, userAgent);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
    }

    public void logout(Jwt jwt) {
        sessions.revokeCurrent(jwt.getId(), JwtUserId.from(jwt));
    }

    public List<SessionResponse> listSessions(Jwt jwt) {
        return sessions.list(JwtUserId.from(jwt), jwt.getId());
    }

    public void revokeSession(Jwt jwt, Long sessionId) {
        sessions.revoke(JwtUserId.from(jwt), sessionId);
    }
}
