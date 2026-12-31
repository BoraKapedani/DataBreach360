package com.databreach360.auth.dto;

import com.databreach360.domain.entity.IncidentTaskComment;
import java.time.Instant;

public record TaskCommentSummary(Long id,Long taskId,Long authorUserId,String body,Instant createdAt) {
    public static TaskCommentSummary from(IncidentTaskComment c){return new TaskCommentSummary(
        c.getId(),c.getTaskId(),c.getAuthorUserId(),c.getBody(),c.getCreatedAt());}
}
