INSERT INTO Roles (code, name, description) VALUES
('SYSTEM_ADMINISTRATOR', 'System Administrator', 'Full platform administration and security configuration.'),
('INCIDENT_MANAGER', 'Incident Manager', 'Coordinates incident ownership, classification, assignment, and closure.'),
('SECURITY_ANALYST', 'Security Analyst', 'Performs incident triage, investigation, and response updates.'),
('FORENSIC_INVESTIGATOR', 'Forensic Investigator', 'Manages evidence integrity and chain of custody.'),
('COMPLIANCE_OFFICER', 'Compliance Officer', 'Oversees audit evidence, compliance records, and reporting.'),
('CLIENT_REPRESENTATIVE', 'Client Representative', 'Views and comments on incidents belonging to the assigned client.');

INSERT INTO Permissions (code, name, description) VALUES
('AUDIT_LOGS_READ', 'Read audit logs', 'View audit trail records.'),
('CHAIN_OF_CUSTODY_MANAGE', 'Manage chain of custody', 'Record and review evidence custody events.'),
('CLIENT_INCIDENT_COMMENTS_CREATE', 'Create client incident comments', 'Add comments to incidents visible to the client.'),
('CLIENT_INCIDENT_UPDATES_READ', 'Read client incident updates', 'View updates shared with the client.'),
('CLIENT_INCIDENTS_READ', 'Read client incidents', 'View incidents belonging to the authenticated client.'),
('COMPLIANCE_REPORTS_MANAGE', 'Manage compliance reports', 'Create and manage compliance reports.'),
('EVIDENCE_ACCESS_LOGS_READ', 'Read evidence access logs', 'Review evidence access history.'),
('EVIDENCE_CREATE', 'Create evidence records', 'Register evidence against an incident.'),
('EVIDENCE_READ', 'Read evidence records', 'View evidence metadata and permitted files.'),
('EVIDENCE_UPDATE', 'Update evidence metadata', 'Update permitted evidence metadata.'),
('EVIDENCE_VERIFY_HASH', 'Verify evidence hash', 'Recompute and compare evidence SHA-256 digests.'),
('INCIDENTS_ASSIGN', 'Assign incidents', 'Assign incidents to response personnel.'),
('INCIDENTS_CLASSIFY', 'Classify incidents', 'Set and update incident classification and severity.'),
('INCIDENTS_CLOSE', 'Close incidents', 'Close incidents after required workflow checks.'),
('INCIDENTS_CREATE', 'Create incidents', 'Register new security incidents.'),
('INCIDENTS_READ', 'Read incidents', 'View incident records within authorized scope.'),
('INCIDENTS_UPDATE', 'Update incidents', 'Update incident records within authorized scope.'),
('NOTIFICATIONS_READ', 'Read notifications', 'View assigned notifications.'),
('PERMISSIONS_MANAGE', 'Manage permissions', 'Manage platform permission definitions.'),
('REPORTS_EXPORT', 'Export reports', 'Export authorized operational and compliance reports.'),
('REPORTS_VIEW', 'View reports', 'View authorized operational reports.'),
('ROLES_MANAGE', 'Manage roles', 'Manage role definitions and mappings.'),
('TASKS_MANAGE', 'Manage response tasks', 'Create, assign, and manage response tasks.'),
('TASKS_READ', 'Read response tasks', 'View authorized response tasks.'),
('TASKS_UPDATE', 'Update response tasks', 'Update assigned response tasks.'),
('USERS_MANAGE', 'Manage users', 'Create, update, disable, and administer user accounts.');

-- System Administrator receives every permission.
INSERT INTO Role_Permissions (role_id, permission_id)
SELECT r.id, p.id
FROM Roles r CROSS JOIN Permissions p
WHERE r.code = 'SYSTEM_ADMINISTRATOR';

-- Incident Manager.
INSERT INTO Role_Permissions (role_id, permission_id)
SELECT r.id, p.id FROM Roles r CROSS JOIN Permissions p
WHERE r.code = 'INCIDENT_MANAGER'
AND p.code IN ('EVIDENCE_READ','INCIDENTS_CREATE','INCIDENTS_READ','INCIDENTS_UPDATE',
'INCIDENTS_ASSIGN','INCIDENTS_CLASSIFY','INCIDENTS_CLOSE','NOTIFICATIONS_READ',
'REPORTS_VIEW','REPORTS_EXPORT','TASKS_MANAGE','TASKS_READ','TASKS_UPDATE');

-- Security Analyst.
INSERT INTO Role_Permissions (role_id, permission_id)
SELECT r.id, p.id FROM Roles r CROSS JOIN Permissions p
WHERE r.code = 'SECURITY_ANALYST'
AND p.code IN ('EVIDENCE_READ','INCIDENTS_READ','INCIDENTS_UPDATE','INCIDENTS_CLASSIFY',
'NOTIFICATIONS_READ','REPORTS_VIEW','TASKS_READ','TASKS_UPDATE');

-- Forensic Investigator.
INSERT INTO Role_Permissions (role_id, permission_id)
SELECT r.id, p.id FROM Roles r CROSS JOIN Permissions p
WHERE r.code = 'FORENSIC_INVESTIGATOR'
AND p.code IN ('EVIDENCE_CREATE','EVIDENCE_READ','EVIDENCE_UPDATE','EVIDENCE_VERIFY_HASH',
'CHAIN_OF_CUSTODY_MANAGE','EVIDENCE_ACCESS_LOGS_READ','INCIDENTS_READ','INCIDENTS_UPDATE',
'NOTIFICATIONS_READ','TASKS_READ','TASKS_UPDATE');

-- Compliance Officer.
INSERT INTO Role_Permissions (role_id, permission_id)
SELECT r.id, p.id FROM Roles r CROSS JOIN Permissions p
WHERE r.code = 'COMPLIANCE_OFFICER'
AND p.code IN ('AUDIT_LOGS_READ','COMPLIANCE_REPORTS_MANAGE','EVIDENCE_ACCESS_LOGS_READ',
'EVIDENCE_READ','INCIDENTS_READ','REPORTS_VIEW','REPORTS_EXPORT');

-- Client Representative.
INSERT INTO Role_Permissions (role_id, permission_id)
SELECT r.id, p.id FROM Roles r CROSS JOIN Permissions p
WHERE r.code = 'CLIENT_REPRESENTATIVE'
AND p.code IN ('CLIENT_INCIDENTS_READ','CLIENT_INCIDENT_UPDATES_READ',
'CLIENT_INCIDENT_COMMENTS_CREATE','NOTIFICATIONS_READ');
