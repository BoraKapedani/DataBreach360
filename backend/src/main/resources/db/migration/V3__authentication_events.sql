CREATE TABLE Authentication_Events (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    user_id BIGINT NULL,
    email NVARCHAR(254) NOT NULL,
    success BIT NOT NULL,
    source_ip NVARCHAR(45) NULL,
    user_agent NVARCHAR(500) NULL,
    occurred_at DATETIME2 NOT NULL,
    CONSTRAINT fk_auth_events_user FOREIGN KEY (user_id) REFERENCES Users(id)
);

CREATE INDEX ix_auth_events_occurred_at ON Authentication_Events(occurred_at);
CREATE INDEX ix_auth_events_email ON Authentication_Events(email);
CREATE INDEX ix_auth_events_success ON Authentication_Events(success);
