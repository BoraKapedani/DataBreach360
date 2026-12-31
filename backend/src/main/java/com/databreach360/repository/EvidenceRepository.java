package com.databreach360.repository;

import com.databreach360.domain.entity.Evidence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EvidenceRepository extends JpaRepository<Evidence, Long> {
    List<Evidence> findAllByIncidentIdOrderByRecordedAtDesc(Long incidentId);
    Optional<Evidence> findByIdAndIncidentId(Long id, Long incidentId);
    boolean existsBySha256(String sha256);
}
