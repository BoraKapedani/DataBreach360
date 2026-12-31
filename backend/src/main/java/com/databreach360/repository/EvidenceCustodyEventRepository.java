package com.databreach360.repository;

import com.databreach360.domain.entity.EvidenceCustodyEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EvidenceCustodyEventRepository extends JpaRepository<EvidenceCustodyEvent, Long> {
    List<EvidenceCustodyEvent> findAllByEvidenceIdOrderByOccurredAtAsc(Long evidenceId);
}
