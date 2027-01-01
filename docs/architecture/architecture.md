# Architecture and security boundaries

## Core records

- **User / Role / Permission**: identity and authorization catalogue.
- **Client**: tenant/customer boundary for business records.
- **Incident**: lifecycle, severity, client ownership, reporter, and assignee.
- **Evidence**: metadata, SHA-256 digest, storage key, and uploader.
- **Incident tasks and history**: response workflow, comments, and recorded state changes.
- **Audit log**: actor, action, resource, timestamp, and source address.

## Trust boundaries

- Browser clients are untrusted.
- The API must derive the actor and client scope from the authenticated server-side principal.
- A client identifier supplied by a browser must never determine which tenant's records are returned.
- Evidence binaries belong in private object/file storage. The database stores metadata and an opaque storage key.

## Security invariants

1. Client-scoped reads and writes must include the authenticated client's ID in repository/service predicates.
2. A stored digest is not proof of integrity; verification must recompute SHA-256 from the retrieved object.
3. Audit records are append-only through application services. No update/delete API should be exposed.
4. State transitions are validated centrally and audited.
5. Secrets, evidence files, and real incident data are excluded from Git.
6. Authentication and authorization must be implemented before exposing operational endpoints.
