package com.databreach360;

import com.databreach360.domain.entity.Incident;
import com.databreach360.domain.enums.IncidentSeverity;
import com.databreach360.domain.enums.IncidentStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Databreach360ApplicationTests {
    @Test
    void newIncidentStartsInNewStatus() {
        Incident incident = new Incident(
            "DB360-TEST-001",
            "Synthetic test incident",
            "This record contains no real incident information.",
            IncidentSeverity.HIGH,
            10L,
            20L
        );

        assertEquals(IncidentStatus.NEW, incident.getStatus());
        assertEquals(IncidentSeverity.HIGH, incident.getSeverity());
        assertEquals(10L, incident.getClientId());
    }
}
