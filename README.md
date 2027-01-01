# DataBreach360

**Data Breach Management System for ABC Cybersecurity**

DataBreach360 is a web-based platform for managing data-breach incidents, response tasks, digital evidence, users, clients, authentication sessions, and security/audit activity.

## Technology stack

- **Backend:** Java 21, Spring Boot 3, Spring Security, Spring Data JPA
- **Database:** Microsoft SQL Server
- **Database migrations:** Flyway
- **Authentication:** JWT bearer tokens and server-side session revocation
- **Frontend:** HTML, CSS, and JavaScript
- **Build and tests:** Maven, JUnit, Spring Boot Test
- **CI:** GitHub Actions

## Repository layout

- `backend/` — REST API, domain model, security, repositories, tests, and Flyway migrations.
- `frontend/` — browser interface (`index.html`, `css/`, and `js/`).
- `docs/` — setup, architecture, security, and development documentation.
- `.github/workflows/` — automated CI checks.

## Documentation

Start with the [documentation index](docs/README.md).

Important guides:
- [Windows local setup](docs/development/local-development-windows.md)
- [Architecture](docs/architecture/architecture.md)
- [Authentication and sessions](docs/security/authentication.md)
- [Audit logging](docs/security/audit-logging.md)

## Local development

The backend requires Java 21, Maven, and a dedicated SQL Server development database. Follow the [Windows setup guide](docs/development/local-development-windows.md) before starting the API.

From the `backend` directory, after configuring the required environment variables:

```bat
mvn spring-boot:run
```

The API uses port 8080 by default. The status endpoint is `GET /api/v1/status`.

## Security principles

- Passwords are stored as BCrypt hashes.
- API access uses short-lived signed JWT bearer tokens.
- Server-side sessions support revocation.
- User provisioning is restricted by the `USERS_MANAGE` permission.
- Roles and permissions are managed separately.
- Evidence files must be stored privately; the database stores metadata and storage keys.
- Client data access must be scoped server-side to the authenticated client.
- Secrets, local environment files, native authentication DLLs, and evidence data must never be committed.

## Project status

The repository contains the backend foundation, frontend dashboard shell, Flyway migrations, automated backend tests, and CI checks. A passing unit-test suite does not by itself confirm a live SQL Server connection or end-to-end workflow integration.
