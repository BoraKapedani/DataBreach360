package com.databreach360.auth;

import com.databreach360.auth.dto.LoginRequest;
import com.databreach360.auth.dto.SessionResponse;
import com.databreach360.auth.dto.TokenResponse;
import com.databreach360.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return authService.login(request, httpRequest);
    }

    @GetMapping("/me")
    public Map<String, Object> currentUser(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();
        return Map.of("userId", jwt.getClaim("uid"), "fullName", jwt.getClaimAsString("name"),
            "email", jwt.getSubject(), "authorities", authentication.getAuthorities().stream()
                .map(a -> a.getAuthority()).sorted().toList());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(Authentication authentication) {
        authService.logout((Jwt) authentication.getPrincipal());
    }

    @GetMapping("/sessions")
    public List<SessionResponse> sessions(Authentication authentication) {
        return authService.listSessions((Jwt) authentication.getPrincipal());
    }

    @DeleteMapping("/sessions/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeSession(@PathVariable Long sessionId, Authentication authentication) {
        authService.revokeSession((Jwt) authentication.getPrincipal(), sessionId);
    }
}
