# Audit logging

DataBreach360 records business and security activity in three complementary stores:

- `Audit_Logs` records application actions against business resources. Current writers include incident creation, detail updates, status transitions, incident-task creation/updates/comments, evidence uploads, and evidence hash verification outcomes.
- Authentication events are recorded separately by `AuthenticationAuditService`, including successful and failed login attempts.
- `User_Sessions` tracks issued sessions and their revocation state. Session lifecycle records are not a substitute for the general business audit stream.

## Read API

The general audit log is available through:

`GET /api/v1/admin/security/audit-logs`

Access is restricted to authenticated principals with the `AUDIT_LOGS_READ` authority.

| Query parameter | Default | Validation |
| --- | ---: | --- |
| `page` | `0` | Zero-based; must be 0 or greater |
| `size` | `25` | Must be between 1 and 100 |

Results are ordered by `occurredAt` descending (newest first). The response contains:

- `items`: audit entries with id, actor user id, action, resource type/id, summary, source IP, and occurrence timestamp.
- `page`, `size`: the effective page and page size.
- `totalElements`, `totalPages`: pagination metadata.

Example request:

```http
GET /api/v1/admin/security/audit-logs?page=0&size=25
```

The endpoint currently provides pagination only; actor, resource, action, and date filters are not implemented. Authentication event data is not merged into this response and remains available through its separately protected endpoint.

## Integrity

Migration `V11__enforce_audit_logs_append_only.sql` creates a SQL Server trigger that rejects UPDATE and DELETE statements against `Audit_Logs`. Application code should only append audit records; corrections should be represented by a new audit event rather than rewriting an old one.

This database control protects against ordinary application-level changes, but it is not a substitute for restricting database administrator access, protecting backups, monitoring privileged database activity, or exporting logs to a separately controlled system.

## Current coverage

| Area | Recorded events |
| --- | --- |
| Incidents | Created, details updated, status changed |
| Incident tasks | Created, updated, comment added |
| Evidence | Uploaded, hash verified, hash mismatch |
| Authentication | Login success and failure (separate authentication event table) |
| Sessions | Session creation and revocation state |

## Deployment note

The V11 migration has been committed to the `rebuild/foundation` branch. It has not been applied to a running SQL Server database as part of this repository change. Apply it through the normal Flyway migration process after reviewing the target environment and taking the usual database backup.
