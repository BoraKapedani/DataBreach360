# Authentication and authorization

DataBreach360 uses stateless bearer-token authentication.

## Endpoints

- `POST /api/v1/auth/login` — authenticate with email and password; returns a short-lived JWT.
- `GET /api/v1/auth/me` — returns the authenticated account and its current authorities.
- `GET /api/v1/admin/users` — list user accounts; requires `USERS_MANAGE`.
- `POST /api/v1/admin/users` — create an account and assign existing role codes; requires `USERS_MANAGE`.
- `PATCH /api/v1/admin/users/{id}/disable` — disable an account; requires `USERS_MANAGE`.
- `GET /api/v1/admin/security/authentication-events` — paginated authentication history; requires `AUDIT_LOGS_READ`.
- `GET /api/v1/status` — public API status check.

Send protected requests with:

```http
Authorization: Bearer <accessToken>
```

## Required environment

Never commit production secrets or local database credentials. Configure these values in the process environment or deployment secret manager:

| Variable | Purpose |
|---|---|
| `DB_URL` | SQL Server JDBC URL |
| `DB_USERNAME` / `DB_PASSWORD` | Database credentials, if SQL authentication is used |
| `JWT_SECRET` | Base64-encoded random key containing at least 32 bytes |
| `JWT_EXPIRATION_MINUTES` | Token lifetime; defaults to 15 |
| `SERVER_PORT` | API port; defaults to 8080 |
| `CORS_ALLOWED_ORIGINS` | Frontend origins, comma-separated |
| `BOOTSTRAP_ADMIN_ENABLED` | Set to true only for the initial administrator bootstrap |
| `BOOTSTRAP_ADMIN_FULL_NAME` | Initial administrator's display name |
| `BOOTSTRAP_ADMIN_EMAIL` | Initial administrator's email |
| `BOOTSTRAP_ADMIN_PASSWORD` | Initial administrator password (minimum 14 characters) |

Generate a JWT key with OpenSSL:

```bash
openssl rand -base64 32
```

Set the resulting value as `JWT_SECRET`. Never use a public example as a real secret.

## Initial administrator

The V2 migration seeds the role and permission catalogue. To create the first administrator, temporarily set `BOOTSTRAP_ADMIN_ENABLED=true` and provide all three bootstrap identity variables. Start the backend once. The bootstrap routine creates the account only if its email does not already exist. Then disable the bootstrap flag and remove the bootstrap password from the runtime environment.

The password is stored as a BCrypt hash. Login errors do not disclose whether an email exists.

## User administration

There is no public self-registration endpoint. Account creation is restricted to authenticated users with `USERS_MANAGE`. Role codes must already exist in the database. Only a user holding the System Administrator role can assign `SYSTEM_ADMINISTRATOR`. An administrator cannot disable their own account through this endpoint.

## Authentication event monitoring

Migration V3 creates `Authentication_Events`. Successful and failed login attempts are recorded with the submitted email, account ID when known, source IP, user-agent and timestamp. Passwords and tokens are never written to this log. Failed attempts for unknown email addresses are also retained, with a null user ID.

Users with `AUDIT_LOGS_READ` can read the newest events through the paginated security endpoint. The page size is limited to 100 records.

## Authorization model

The JWT signature and expiration are validated on every request. The token identifies the account, but roles and permissions are reloaded from the database for each authenticated request. This ensures that disabling a user or client, or changing the user's role/permissions, takes effect immediately for already-issued tokens. The database must therefore be available for protected requests.

Role authorities use the `ROLE_` prefix; permissions retain their catalogue codes. Method-level authorization uses `hasRole(...)` or `hasAuthority(...)`.

## Remaining security work

- Add login throttling and account lockout.
- Add refresh-token rotation and explicit logout/session revocation.
- Enforce client/tenant scope in every incident and evidence query. A role alone is not tenant isolation.
