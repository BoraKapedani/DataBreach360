package com.databreach360.repository;

import com.databreach360.domain.entity.IncidentTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface IncidentTaskRepository extends JpaRepository<IncidentTask,Long> {
    List<IncidentTask> findAllByIncidentIdOrderByCreatedAtDesc(Long incidentId);
    Optional<IncidentTask> findByIdAndIncidentId(Long id,Long incidentId);
}
