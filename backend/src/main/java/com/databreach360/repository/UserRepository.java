package com.databreach360.repository;

import com.databreach360.domain.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    @EntityGraph(attributePaths = {"roles", "roles.permissions", "client"})
    Optional<User> findByEmailIgnoreCase(String email);
    @EntityGraph(attributePaths = {"roles", "client"})
    List<User> findAllByOrderByCreatedAtDesc();
    boolean existsByEmailIgnoreCase(String email);
}
