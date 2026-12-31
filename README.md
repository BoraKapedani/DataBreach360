# DataBreach360

Data Breach Management System for ABC Cybersecurity.

## Project structure

- `backend/` — Spring Boot 3 / Java 21 REST API, SQL Server persistence, Flyway migrations and JWT security.
- `frontend/` — responsive dashboard shell.
- `docs/` — architecture and security documentation.

## Backend quick start

Requires Java 21, Maven, and SQL Server. Configure the database and security environment variables before starting the API. See [Local development on Windows](docs/local-development-windows.md) for a safe step-by-step setup, and [Authentication and authorization](docs/authentication.md) for the security model and API endpoints.

From the backend directory:

```bash
mvn spring-boot:run
```

The API listens on port 8080 by default. Check `GET /api/v1/status` for the application status.

## Security principles

- Passwords are stored using BCrypt.
- API access uses short-lived signed JWT bearer tokens.
- User provisioning is restricted by the `USERS_MANAGE` permission.
- Roles and permissions are managed separately.
- Evidence files must be stored privately; the database stores metadata and storage keys.
- Client data access must be scoped server-side to the authenticated client.
- Secrets, local environment files, and evidence data must never be committed.
