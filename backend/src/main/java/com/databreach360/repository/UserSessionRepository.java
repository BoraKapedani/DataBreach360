package com.databreach360.repository;

import com.databreach360.domain.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    Optional<UserSession> findByTokenId(String tokenId);
    List<UserSession> findByUserIdOrderByIssuedAtDesc(Long userId);
    Optional<UserSession> findByIdAndUserId(Long id, Long userId);
}
