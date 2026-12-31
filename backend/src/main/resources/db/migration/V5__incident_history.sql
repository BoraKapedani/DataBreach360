CREATE TABLE Incident_History (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    incident_id BIGINT NOT NULL,
    actor_user_id BIGINT NOT NULL,
    event_type NVARCHAR(40) NOT NULL,
    from_status NVARCHAR(30) NULL,
    to_status NVARCHAR(30) NULL,
    details NVARCHAR(1000) NULL,
    occurred_at DATETIME2 NOT NULL,
    CONSTRAINT fk_incident_history_incident FOREIGN KEY (incident_id) REFERENCES Incidents(id),
    CONSTRAINT fk_incident_history_actor FOREIGN KEY (actor_user_id) REFERENCES Users(id)
);
CREATE INDEX ix_incident_history_incident ON Incident_History(incident_id, occurred_at);
