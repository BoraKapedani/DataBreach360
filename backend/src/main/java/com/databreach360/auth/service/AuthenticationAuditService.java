package com.databreach360.auth.service;

import com.databreach360.domain.entity.AuthenticationEvent;
import com.databreach360.repository.AuthenticationEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationAuditService {
    private final AuthenticationEventRepository events;
    public AuthenticationAuditService(AuthenticationEventRepository events) { this.events = events; }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(Long userId, String email, boolean success, String sourceIp, String userAgent) {
        String safeAgent = userAgent == null ? null :
            userAgent.substring(0, Math.min(userAgent.length(), 500));
        events.save(new AuthenticationEvent(userId, email, success, sourceIp, safeAgent));
    }
}
