# Local development on Windows

This guide configures the API for a **dedicated development database**. The current project setup uses the SQL Server database named `DataBreach360` and Windows integrated authentication. Do not point the application at a production database or a database containing data that must be preserved.

## 1. Prerequisites

- Java 21 (`java -version`)
- Maven 3.9+ (`mvn -version`)
- SQL Server with TCP/IP enabled
- SSMS access to the dedicated `DataBreach360` database
- The Microsoft SQL Server JDBC driver, supplied through Maven

## 2. Confirm the SQL Server TCP port

In **SSMS → New Query** (not CMD), run:

```sql
SELECT
    DB_NAME() AS database_name,
    net_transport,
    local_net_address,
    local_tcp_port,
    auth_scheme
FROM sys.dm_exec_connections
WHERE session_id = @@SPID;
```

Confirm that the database is `DataBreach360` and note the TCP address and port. The port can change after a SQL Server restart, so recheck it if the connection later stops working.

## 3. Configure the Windows JDBC authentication DLL

The project uses Microsoft JDBC driver version 12.10.2. For a 64-bit Java runtime, download the matching Microsoft authentication package:

[Microsoft JDBC 12.10.2 authentication package](https://github.com/microsoft/mssql-jdbc/releases/download/v12.10.2/mssql-jdbc_auth.zip)

Extract `mssql-jdbc_auth-12.10.2.x64.dll` into:

```text
backend\tools\sqljdbc-auth\
```

This is a local dependency and is intentionally excluded from Git. Do not commit the DLL.

In the same CMD window opened in the `backend` directory, add the folder to PATH:

```bat
set "PATH=%CD%\tools\sqljdbc-auth;%PATH%"
```

The DLL architecture must match the Java runtime architecture. Check with:

```bat
java -XshowSettings:properties -version 2>&1 | findstr "os.arch"
```

## 4. Set environment variables in CMD

Run these commands in **Command Prompt (cmd.exe)** from the `backend` directory. Replace the sample host and port with the values confirmed in SSMS.

```bat
set "DB_URL=jdbc:sqlserver://192.168.56.1:63738;databaseName=DataBreach360;encrypt=true;trustServerCertificate=true;integratedSecurity=true"
set "JWT_EXPIRATION_MINUTES=15"
set "CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:5174"
set "BOOTSTRAP_ADMIN_ENABLED=false"
```

The URL above reflects one local development configuration; it is not a universal SQL Server address. Update its host and port if SSMS reports different values.

Because this setup uses Windows integrated authentication, `DB_USERNAME` and `DB_PASSWORD` are not required. The Windows account running the backend must have the necessary database permissions.

Generate a fresh JWT secret using Windows PowerShell 5.1 from CMD:

```bat
for /f "delims=" %i in ('powershell -NoProfile -Command "$rng = New-Object System.Security.Cryptography.RNGCryptoServiceProvider; $bytes = New-Object byte[] 32; $rng.GetBytes($bytes); [Convert]::ToBase64String($bytes); $rng.Dispose()"') do set "JWT_SECRET=%i"
```

Check only whether it is set; do not print or share its value:

```bat
if defined JWT_SECRET (echo JWT_SECRET: SET) else (echo JWT_SECRET: MISSING)
```

These variables exist only in the current CMD session. If you open a new terminal, configure them again. Never commit secrets or paste them into issue trackers or chat.

## 5. Start the backend

Only after confirming the database URL, JWT secret, and native DLL:

```bat
mvn clean spring-boot:run
```

Flyway applies pending migrations on startup, then Hibernate validates the mapped schema. If startup fails, inspect the first Flyway or Hibernate error. Do not delete tables or edit Flyway schema history to bypass a migration failure.

## 6. Verify the API

Open:

```text
http://localhost:8080/api/v1/status
```

The status endpoint confirms that the web application responds. It does not by itself prove that authentication, database operations, permissions, evidence storage, or every workflow is working.

## 7. Bootstrap administrator

Bootstrap provisioning is disabled by default. Enable it only when intentionally creating the initial local administrator account, and provide a unique local-only password through environment variables. After the account is created, disable bootstrap and clear the bootstrap password variable. Keep all credentials private.

## 8. Run automated tests

From the `backend` directory:

```bat
mvn --batch-mode test
```

The GitHub Actions workflow checks frontend JavaScript syntax and runs the Maven test suite. Unit tests do not replace integration testing against SQL Server.

## 9. Database migration safety

Flyway migrations are versioned under `backend/src/main/resources/db/migration/`.

- Use the dedicated development database.
- Back up any database before applying migrations.
- Never delete or edit Flyway's schema history to bypass an error.
- Migration V9 intentionally stops if incident, evidence, or audit records reference nonexistent users. Investigate and resolve data inconsistencies deliberately; do not delete records merely to make the migration pass.
- The repository does not currently provide an automated SQL Server container or database provisioning script.

## Current limitations

- The frontend is a dashboard shell and requires the backend for authenticated workflows.
- Evidence files must be stored outside the database in a private location with suitable filesystem permissions.
- Production deployment still requires HTTPS, managed secrets, backups, monitoring, rate limiting, and a reviewed evidence-retention policy.
