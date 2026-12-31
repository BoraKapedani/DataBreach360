# DataBreach360

**Data Breach Management System for ABC Cybersecurity**

A role-based platform for coordinating security incidents, preserving digital evidence, maintaining chain of custody, and producing audit-ready compliance records.

## Current milestone

The `rebuild/foundation` branch establishes the Spring Boot backend, initial SQL Server schema, and core domain model. Authentication, authorization enforcement, incident workflows, evidence storage, client isolation, and the user interface follow in separate milestones.

## Roles

- **System Administrator** — platform configuration, users, roles, and permissions.
- **Incident Manager** — incident ownership, classification, assignment, and closure.
- **Security Analyst** — triage, investigation, updates, and response tasks.
- **Forensic Investigator** — evidence handling, integrity verification, and chain of custody.
- **Compliance Officer** — audit records, compliance evidence, and reporting.
- **Client Representative** — access only to incidents and updates belonging to their organization.

Role names are not an authorization boundary. Client isolation must be enforced in backend queries and services.

## Stack

Java 21 · Spring Boot 3.5 · Spring Web · Spring Data JPA · Bean Validation · Actuator · Flyway · Microsoft SQL Server · Maven.

## Local setup

1. Install JDK 21 and SQL Server.
2. Create a database named `DataBreach360`.
3. Configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` as environment variables.
4. From `backend`, run `mvnw.cmd spring-boot:run` on Windows or `./mvnw spring-boot:run` on macOS/Linux.

Example URL: `jdbc:sqlserver://localhost:1433;databaseName=DataBreach360;encrypt=true;trustServerCertificate=true`.

Never commit production credentials, local configuration, evidence files, or native JDBC authentication libraries.

## Structure

```
backend/src/main/java/com/databreach360/
  domain/entity/
  domain/enums/
  repository/
  web/
backend/src/main/resources/db/migration/
docs/
frontend/
```

## Security principles

- Least privilege and deny-by-default authorization.
- Tenant isolation derived from the authenticated principal, never from a client-supplied ID.
- Append-only audit records for security-relevant actions.
- SHA-256 integrity verification and traceable evidence custody.
- Input validation at API boundaries.
- Secrets and real incident data remain outside version control.

## Roadmap

1. Foundation: architecture, schema migrations, core entities, health endpoint.
2. Identity: authentication, password policy, role/permission enforcement, tenant scoping.
3. Incident management: intake, triage, assignment, lifecycle, comments, response tasks.
4. Evidence: secure storage abstraction, SHA-256 verification, chain of custody.
5. Audit and compliance: immutable trail, reports, export, retention.
6. Frontend: role-aware workspace and operational modules.
7. Hardening: automated tests, threat modelling, observability, deployment review.

Use synthetic data only in development and testing.
