CREATE TABLE Clients (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    code NVARCHAR(30) NOT NULL,
    name NVARCHAR(150) NOT NULL,
    contact_email NVARCHAR(254) NULL,
    active BIT NOT NULL CONSTRAINT df_clients_active DEFAULT 1,
    created_at DATETIME2 NOT NULL,
    CONSTRAINT uk_clients_code UNIQUE (code)
);

-- Preserve any incident records created before client organizations were introduced.
INSERT INTO Clients (code, name, contact_email, active, created_at)
SELECT
    CONCAT('LEGACY-', CAST(source.client_id AS NVARCHAR(20))),
    CONCAT('Legacy Client ', CAST(source.client_id AS NVARCHAR(20))),
    NULL,
    1,
    SYSUTCDATETIME()
FROM (SELECT DISTINCT client_id FROM Incidents) AS source
WHERE NOT EXISTS (
    SELECT 1
    FROM Clients AS existing_client
    WHERE existing_client.code = CONCAT('LEGACY-', CAST(source.client_id AS NVARCHAR(20)))
);

ALTER TABLE Users ADD client_id BIGINT NULL;
ALTER TABLE Users ADD CONSTRAINT fk_users_client
    FOREIGN KEY (client_id) REFERENCES Clients(id);
CREATE INDEX ix_users_client_id ON Users(client_id);

ALTER TABLE Incidents ADD CONSTRAINT fk_incidents_client
    FOREIGN KEY (client_id) REFERENCES Clients(id);

INSERT INTO Permissions (code, name, description)
VALUES ('CLIENTS_MANAGE', 'Manage clients', 'Create, review, and deactivate client organizations.');

INSERT INTO Role_Permissions (role_id, permission_id)
SELECT r.id, p.id
FROM Roles r
CROSS JOIN Permissions p
WHERE r.code = 'SYSTEM_ADMINISTRATOR'
  AND p.code = 'CLIENTS_MANAGE';
