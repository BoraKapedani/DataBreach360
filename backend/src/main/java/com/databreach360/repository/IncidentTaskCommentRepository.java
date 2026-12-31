package com.databreach360.repository;

import com.databreach360.domain.entity.IncidentTaskComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidentTaskCommentRepository extends JpaRepository<IncidentTaskComment,Long> {
    List<IncidentTaskComment> findAllByTaskIdOrderByCreatedAtAsc(Long taskId);
}
