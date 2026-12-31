# Audit logging

DataBreach360 records business and security activity in two complementary streams:

- `Audit_Logs` records application actions against business resources. The current writers include incident creation, detail updates, status transitions, incident-task creation/updates/comments, evidence uploads, and evidence hash verification outcomes.
- Authentication events are recorded separately by `AuthenticationAuditService`, including successful and failed login attempts. User sessions are tracked in `User_Sessions`.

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
| Sessions | Session creation and revocation (session state table) |

Read-only list/history endpoints for the general audit log are not currently exposed as a dedicated API. Any future endpoint must be restricted to an explicit audit-read permission, paginated, and must not expose sensitive authentication data or secrets.

## Deployment note

The V11 migration has been committed to the `rebuild/foundation` branch. It has not been applied to a running SQL Server database as part of this repository change. Apply it through the normal Flyway migration process after reviewing the target environment and taking the usual database backup.
