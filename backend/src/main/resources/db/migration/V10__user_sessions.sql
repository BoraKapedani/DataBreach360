CREATE TABLE User_Sessions (
    id BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT pk_user_sessions PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_id NVARCHAR(36) NOT NULL,
    issued_at DATETIME2 NOT NULL,
    expires_at DATETIME2 NOT NULL,
    revoked_at DATETIME2 NULL,
    source_ip NVARCHAR(45) NULL,
    user_agent NVARCHAR(500) NULL,
    CONSTRAINT fk_user_sessions_user FOREIGN KEY (user_id) REFERENCES Users(id),
    CONSTRAINT uk_user_sessions_token_id UNIQUE (token_id),
    CONSTRAINT ck_user_sessions_expiry CHECK (expires_at > issued_at)
);
CREATE INDEX ix_user_sessions_user_issued ON User_Sessions(user_id, issued_at DESC);
CREATE INDEX ix_user_sessions_expiry ON User_Sessions(expires_at);
