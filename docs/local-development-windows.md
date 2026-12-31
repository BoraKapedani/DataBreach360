# Local development on Windows

This guide starts the API against a **dedicated, disposable SQL Server development database**. Do not point the application at a production database or an existing database containing data you need to preserve.

## 1. Prerequisites

- Java 21 (verify with `java -version`)
- Maven 3.9+ (verify with `mvn -version`)
- SQL Server with TCP/IP enabled and a known TCP port
- A SQL Server login with permission to create and alter tables in the dedicated development database

The project does not currently include a SQL Server container or an automatic database provisioning script. Create an empty database yourself in SSMS, for example `DataBreach360_Dev`.

## 2. Confirm the database target

In SSMS, verify the server/instance, TCP port, authentication mode, and database name. The JDBC URL below is only an example for a local SQL Server listening on port 1433:

```text
jdbc:sqlserver://localhost:1433;databaseName=DataBreach360_Dev;encrypt=true;trustServerCertificate=true
```

Replace the host, port, and database name with the values for your local SQL Server. Do not use this example unchanged unless it matches your SQL Server configuration.

## 3. Configure environment variables in CMD

Open **Command Prompt (cmd.exe)** in the repository's `backend` directory. Set values in that same terminal session:

```bat
set DB_URL=jdbc:sqlserver://localhost:1433;databaseName=DataBreach360_Dev;encrypt=true;trustServerCertificate=true
set DB_USERNAME=YOUR_LOCAL_SQL_LOGIN
set DB_PASSWORD=YOUR_LOCAL_SQL_PASSWORD
set JWT_SECRET=PASTE_A_FRESH_BASE64_SECRET_HERE
set JWT_EXPIRATION_MINUTES=15
set CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:5174
set BOOTSTRAP_ADMIN_ENABLED=true
set BOOTSTRAP_ADMIN_FULL_NAME=Local System Administrator
set BOOTSTRAP_ADMIN_EMAIL=admin-local@example.test
set BOOTSTRAP_ADMIN_PASSWORD=REPLACE_WITH_A_UNIQUE_PASSWORD_AT_LEAST_14_CHARACTERS
```

Generate a fresh JWT secret using OpenSSL:

```bat
openssl rand -base64 32
```

Copy its output into `JWT_SECRET`. Do not reuse a sample secret or commit any of these values. Use a unique local-only bootstrap password and never publish it.

If SQL Server uses Windows integrated authentication instead of SQL authentication, the connection URL and JDBC driver configuration need to be set up for that mode; the example above assumes SQL authentication.

## 4. Start the backend

Still in the `backend` directory:

```bat
mvn clean spring-boot:run
```

On first startup against the empty development database, Flyway applies the migrations. Hibernate then validates the mapped schema. If startup fails, stop and inspect the first Flyway or Hibernate error; do not try to fix it by deleting tables or editing migration history manually.

## 5. Verify the API

Open this URL:

```text
http://localhost:8080/api/v1/status
```

Expected response:

```json
{
  "application": "DataBreach360",
  "status": "running"
}
```

This status endpoint confirms that the web application responds; it does not by itself prove that login, permissions, evidence storage, or every database workflow is functioning.

## 6. Secure the bootstrap account

After the first successful startup:

1. Stop the backend with Ctrl+C.
2. In the same CMD window, disable bootstrap:

```bat
set BOOTSTRAP_ADMIN_ENABLED=false
set BOOTSTRAP_ADMIN_PASSWORD=
```

3. Start the backend again with `mvn spring-boot:run`.

The bootstrap account is created only when its email does not already exist. Keep its credentials private.

## 7. Run automated backend tests

From the `backend` directory:

```bat
mvn --batch-mode test
```

The GitHub Actions workflow also checks frontend JavaScript syntax and runs the Maven test suite on pushes to `rebuild/**`.

## 8. Important database migration warning

Flyway migrations V1–V9 are versioned schema changes. V1 creates the foundational tables; later migrations add tenancy, history, evidence custody, incident tasks, and additional constraints.

- Use an empty, dedicated development database for the first run.
- Back up any database before considering migration.
- Never delete or edit Flyway's schema history table to bypass a migration error.
- Do not run these migrations against an existing database until its schema and data have been reviewed and a tested backup/restore path exists.
- Migration V9 intentionally stops if it finds incident/evidence/audit records referencing nonexistent users. Resolve such data inconsistencies deliberately before applying it; do not delete records merely to make migration pass.

## Current limitations

- The frontend is a static dashboard and requires the backend to be running for authenticated workflows.
- Evidence files are stored outside the database. Configure a private storage location with suitable filesystem permissions before using real evidence.
- Production deployment still requires a managed secrets store, HTTPS, backups, monitoring, rate limiting, and a reviewed evidence-retention policy.
