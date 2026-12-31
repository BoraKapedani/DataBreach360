CREATE TABLE Roles (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    code NVARCHAR(60) NOT NULL UNIQUE,
    name NVARCHAR(100) NOT NULL,
    description NVARCHAR(500) NULL
);

CREATE TABLE Permissions (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    code NVARCHAR(100) NOT NULL UNIQUE,
    name NVARCHAR(150) NOT NULL,
    description NVARCHAR(500) NULL
);

CREATE TABLE Users (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    full_name NVARCHAR(120) NOT NULL,
    email NVARCHAR(254) NOT NULL UNIQUE,
    password_hash NVARCHAR(255) NOT NULL,
    enabled BIT NOT NULL CONSTRAINT df_users_enabled DEFAULT 1,
    created_at DATETIME2 NOT NULL
);

CREATE TABLE User_Roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    CONSTRAINT pk_user_roles PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES Users(id),
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES Roles(id)
);

CREATE TABLE Role_Permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    CONSTRAINT pk_role_permissions PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES Roles(id),
    CONSTRAINT fk_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES Permissions(id)
);

CREATE TABLE Incidents (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    reference_code NVARCHAR(30) NOT NULL UNIQUE,
    title NVARCHAR(180) NOT NULL,
    description NVARCHAR(5000) NOT NULL,
    status NVARCHAR(30) NOT NULL,
    severity NVARCHAR(20) NOT NULL,
    client_id BIGINT NOT NULL,
    reported_by_user_id BIGINT NOT NULL,
    assigned_to_user_id BIGINT NULL,
    created_at DATETIME2 NOT NULL,
    updated_at DATETIME2 NOT NULL,
    version BIGINT NULL
);
CREATE INDEX ix_incidents_status ON Incidents(status);
CREATE INDEX ix_incidents_created_at ON Incidents(created_at);
CREATE INDEX ix_incidents_client_id ON Incidents(client_id);

CREATE TABLE Evidence (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    incident_id BIGINT NOT NULL,
    file_name NVARCHAR(180) NOT NULL,
    media_type NVARCHAR(100) NOT NULL,
    file_size_bytes BIGINT NOT NULL,
    sha256 NVARCHAR(64) NOT NULL,
    storage_key NVARCHAR(500) NOT NULL,
    uploaded_by_user_id BIGINT NOT NULL,
    recorded_at DATETIME2 NOT NULL,
    CONSTRAINT fk_evidence_incident FOREIGN KEY (incident_id) REFERENCES Incidents(id)
);
CREATE INDEX ix_evidence_incident_id ON Evidence(incident_id);
CREATE INDEX ix_evidence_sha256 ON Evidence(sha256);

CREATE TABLE Audit_Logs (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    actor_user_id BIGINT NOT NULL,
    action NVARCHAR(100) NOT NULL,
    resource_type NVARCHAR(80) NOT NULL,
    resource_id NVARCHAR(80) NOT NULL,
    summary NVARCHAR(1000) NULL,
    source_ip NVARCHAR(45) NULL,
    occurred_at DATETIME2 NOT NULL
);
CREATE INDEX ix_audit_logs_occurred_at ON Audit_Logs(occurred_at);
CREATE INDEX ix_audit_logs_actor ON Audit_Logs(actor_user_id);
CREATE INDEX ix_audit_logs_resource ON Audit_Logs(resource_type, resource_id);
