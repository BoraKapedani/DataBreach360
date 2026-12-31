package com.databreach360.repository;

import com.databreach360.domain.entity.Incident;
import com.databreach360.domain.enums.IncidentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    Page<Incident> findAllByClientId(Long clientId, Pageable pageable);
    Page<Incident> findAllByClientIdAndStatus(Long clientId, IncidentStatus status, Pageable pageable);
    Page<Incident> findAllByStatus(IncidentStatus status, Pageable pageable);
    Optional<Incident> findByIdAndClientId(Long id, Long clientId);
    boolean existsByReferenceCode(String referenceCode);
}
