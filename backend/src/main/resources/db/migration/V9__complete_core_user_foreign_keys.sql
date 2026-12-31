-- Complete referential integrity for core records that store user IDs.
-- Fail with a clear message rather than silently accepting orphaned records.

IF EXISTS (
    SELECT 1
    FROM Incidents i
    LEFT JOIN Users u ON u.id = i.reported_by_user_id
    WHERE u.id IS NULL
)
    THROW 51002, 'Cannot add incident reporter foreign key: orphaned reported_by_user_id values exist.', 1;

IF EXISTS (
    SELECT 1
    FROM Incidents i
    LEFT JOIN Users u ON u.id = i.assigned_to_user_id
    WHERE i.assigned_to_user_id IS NOT NULL AND u.id IS NULL
)
    THROW 51003, 'Cannot add incident assignee foreign key: orphaned assigned_to_user_id values exist.', 1;

IF EXISTS (
    SELECT 1
    FROM Evidence e
    LEFT JOIN Users u ON u.id = e.uploaded_by_user_id
    WHERE u.id IS NULL
)
    THROW 51004, 'Cannot add evidence uploader foreign key: orphaned uploaded_by_user_id values exist.', 1;

IF EXISTS (
    SELECT 1
    FROM Audit_Logs a
    LEFT JOIN Users u ON u.id = a.actor_user_id
    WHERE u.id IS NULL
)
    THROW 51005, 'Cannot add audit actor foreign key: orphaned actor_user_id values exist.', 1;

ALTER TABLE Incidents
    ADD CONSTRAINT fk_incidents_reported_by_user
    FOREIGN KEY (reported_by_user_id) REFERENCES Users(id);

ALTER TABLE Incidents
    ADD CONSTRAINT fk_incidents_assigned_to_user
    FOREIGN KEY (assigned_to_user_id) REFERENCES Users(id);

ALTER TABLE Evidence
    ADD CONSTRAINT fk_evidence_uploaded_by_user
    FOREIGN KEY (uploaded_by_user_id) REFERENCES Users(id);

ALTER TABLE Audit_Logs
    ADD CONSTRAINT fk_audit_logs_actor_user
    FOREIGN KEY (actor_user_id) REFERENCES Users(id);

CREATE INDEX ix_incidents_reported_by_user ON Incidents(reported_by_user_id);
CREATE INDEX ix_incidents_assigned_to_user ON Incidents(assigned_to_user_id);
CREATE INDEX ix_evidence_uploaded_by_user ON Evidence(uploaded_by_user_id);
