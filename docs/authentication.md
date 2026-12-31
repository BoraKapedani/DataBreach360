# Authentication and session management

## Login
`POST /api/v1/auth/login` authenticates the account and returns a signed HS256 bearer token. Each successful login creates a distinct server-side session identified by a random JWT `jti`. The database stores the identifier and session metadata, never the bearer token.

## Session endpoints
- `GET /api/v1/auth/me` returns the authenticated account and current authorities.
- `POST /api/v1/auth/logout` revokes the current session. The endpoint returns 204.
- `GET /api/v1/auth/sessions` lists the authenticated user's sessions, newest first. The response does not expose token identifiers.
- `DELETE /api/v1/auth/sessions/{sessionId}` revokes a session owned by the authenticated user. A session belonging to another user is reported as not found.

## Enforcement
Every bearer token is checked against the `User_Sessions` table after signature, issuer and time validation. Missing, expired or revoked sessions are rejected. Revocation therefore takes effect on the next API request using that token. The migration `V10__user_sessions.sql` creates the session table and indexes; it is applied by Flyway when the application starts against a configured database.
