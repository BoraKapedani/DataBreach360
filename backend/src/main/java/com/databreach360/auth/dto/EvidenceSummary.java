package com.databreach360.auth.dto;

import com.databreach360.domain.entity.Evidence;
import java.time.Instant;

public record EvidenceSummary(Long id, Long incidentId, String fileName, String mediaType,
    Long fileSizeBytes, String sha256, Long uploadedByUserId, Instant recordedAt) {
    public static EvidenceSummary from(Evidence e) {
        return new EvidenceSummary(e.getId(), e.getIncidentId(), e.getFileName(), e.getMediaType(),
            e.getFileSizeBytes(), e.getSha256(), e.getUploadedByUserId(), e.getRecordedAt());
    }
}
