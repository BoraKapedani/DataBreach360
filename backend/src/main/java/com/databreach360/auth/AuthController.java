package com.databreach360.auth;

import com.databreach360.auth.dto.LoginRequest;
import com.databreach360.auth.dto.TokenResponse;
import com.databreach360.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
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
        return Map.of(
            "userId", jwt.getClaim("uid"),
            "fullName", jwt.getClaimAsString("name"),
            "email", jwt.getSubject(),
            "authorities", authentication.getAuthorities().stream()
                .map(a -> a.getAuthority()).sorted().toList()
        );
    }
}
