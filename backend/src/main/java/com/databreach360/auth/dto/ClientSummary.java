package com.databreach360.auth.dto;

import com.databreach360.domain.entity.Client;
import java.time.Instant;

public record ClientSummary(
    Long id, String code, String name, String contactEmail, boolean active, Instant createdAt
) {
    public static ClientSummary from(Client client) {
        return new ClientSummary(client.getId(), client.getCode(), client.getName(),
            client.getContactEmail(), client.isActive(), client.getCreatedAt());
    }
}
