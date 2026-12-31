package com.databreach360.repository;

import com.databreach360.domain.entity.AuthenticationEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthenticationEventRepository extends JpaRepository<AuthenticationEvent, Long> {}
