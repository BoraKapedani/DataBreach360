CREATE TABLE Evidence_Custody_Events (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    evidence_id BIGINT NOT NULL,
    actor_user_id BIGINT NOT NULL,
    event_type NVARCHAR(40) NOT NULL,
    details NVARCHAR(1000) NULL,
    occurred_at DATETIME2 NOT NULL,
    CONSTRAINT fk_evidence_custody_evidence FOREIGN KEY (evidence_id) REFERENCES Evidence(id),
    CONSTRAINT fk_evidence_custody_actor FOREIGN KEY (actor_user_id) REFERENCES Users(id)
);
CREATE INDEX ix_evidence_custody_evidence_time
    ON Evidence_Custody_Events(evidence_id, occurred_at);
