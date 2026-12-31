package com.databreach360.repository;

import com.databreach360.domain.entity.IncidentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidentHistoryRepository extends JpaRepository<IncidentHistory, Long> {
    List<IncidentHistory> findAllByIncidentIdOrderByOccurredAtAsc(Long incidentId);
    List<IncidentHistory> findAllByIncidentIdAndEventTypeInOrderByOccurredAtAsc(
        Long incidentId, List<String> eventTypes);
}
