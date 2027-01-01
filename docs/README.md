# DataBreach360 documentation

Use this index to find the project guides.

## Architecture

- [System architecture and security boundaries](architecture/architecture.md)

## Development

- [Local development on Windows](development/local-development-windows.md)

## Security

- [Authentication and session management](security/authentication.md)
- [Audit logging](security/audit-logging.md)

## Source of truth

- Flyway schema changes: `backend/src/main/resources/db/migration/`
- Runtime configuration keys and defaults: `backend/src/main/resources/application.properties`
- Automated tests: `backend/src/test/`
- CI workflow: `.github/workflows/backend-ci.yml`

Documentation describes the committed implementation and known limitations. A documented feature should not be treated as integration-tested unless a corresponding test or verified deployment result exists.
