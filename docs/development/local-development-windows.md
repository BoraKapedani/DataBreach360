# Local development on Windows

This guide configures the API for a dedicated development database. The current project setup uses SQL Server database `DataBreach360` and Windows integrated authentication. Do not point the application at production or a database containing data that must be preserved.

## 1. Prerequisites

- Java 21 (`java -version`)
- Maven 3.9+ (`mvn -version`)
- SQL Server with TCP/IP enabled
- SSMS access to the dedicated `DataBreach360` database
- Microsoft SQL Server JDBC driver, supplied through Maven

## 2. Confirm the SQL Server TCP port

In **SSMS → New Query** (not CMD), run:

```sql
SELECT DB_NAME() AS database_name, net_transport, local_net_address, local_tcp_port, auth_scheme
FROM sys.dm_exec_connections
WHERE session_id = @@SPID;
```

Confirm the database is `DataBreach360` and note the TCP address and port. The port may change after a SQL Server restart.

## 3. Configure the Windows JDBC authentication DLL

The project uses Microsoft JDBC driver version 12.10.2. For a 64-bit Java runtime, download the matching [Microsoft JDBC 12.10.2 authentication package](https://github.com/microsoft/mssql-jdbc/releases/download/v12.10.2/mssql-jdbc_auth.zip).

Extract `mssql-jdbc_auth-12.10.2.x64.dll` into:

```text
backend\tools\sqljdbc-auth\
```

The DLL is a local dependency and must not be committed. In CMD opened in the `backend` directory:

```bat
set "PATH=%CD%\tools\sqljdbc-auth;%PATH%"
java -XshowSettings:properties -version 2>&1 | findstr "os.arch"
```

The DLL architecture must match the Java runtime architecture.

## 4. Set environment variables in CMD

Run these commands in **Command Prompt (cmd.exe)** from the `backend` directory. Replace the example host and port with the values confirmed in SSMS:

```bat
set "DB_URL=jdbc:sqlserver://192.168.56.1:63738;databaseName=DataBreach360;encrypt=true;trustServerCertificate=true;integratedSecurity=true"
set "JWT_EXPIRATION_MINUTES=15"
set "CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:5174"
set "BOOTSTRAP_ADMIN_ENABLED=false"
```

The host and port above reflect one local configuration, not a universal SQL Server address. Recheck them if the connection fails. With Windows integrated authentication, `DB_USERNAME` and `DB_PASSWORD` are not required. The Windows account running the backend must have the necessary database permissions.

Generate a fresh JWT secret using Windows PowerShell 5.1 from CMD:

```bat
for /f "delims=" %i in ('powershell -NoProfile -Command "$rng = New-Object System.Security.Cryptography.RNGCryptoServiceProvider; $bytes = New-Object byte[] 32; $rng.GetBytes($bytes); [Convert]::ToBase64String($bytes); $rng.Dispose()"') do set "JWT_SECRET=%i"
```

Check only whether it is set; do not print or share its value:

```bat
if defined JWT_SECRET (echo JWT_SECRET: SET) else (echo JWT_SECRET: MISSING)
```

These variables exist only in the current CMD session. Configure them again in a new terminal. Never commit or share secrets.

## 5. Start and verify the backend

Only after confirming the database URL, JWT secret, and native DLL:

```bat
mvn clean spring-boot:run
```

Flyway applies pending migrations on startup, then Hibernate validates the mapped schema. If startup fails, inspect the first Flyway or Hibernate error. Do not delete tables or edit Flyway schema history to bypass a failure.

Open `http://localhost:8080/api/v1/status`. This confirms that the web application responds; it does not prove that authentication, database operations, permissions, evidence storage, or every workflow works.

## 6. Bootstrap administrator

Bootstrap provisioning is disabled by default. Enable it only when intentionally creating the initial local administrator, using a unique local-only password supplied through environment variables. After creation, disable bootstrap and clear the bootstrap password variable. Keep credentials private.

## 7. Run automated tests

From `backend`:

```bat
mvn --batch-mode test
```

GitHub Actions checks frontend JavaScript syntax and runs Maven tests. Unit tests do not replace integration testing against SQL Server.

## 8. Database migration safety

Flyway migrations are stored under `backend/src/main/resources/db/migration/`.

- Use the dedicated development database and back it up before migrations.
- Never delete or edit Flyway schema history to bypass an error.
- Migration V9 intentionally stops if incident, evidence, or audit records reference nonexistent users. Investigate and resolve inconsistencies deliberately; do not delete records merely to make migration pass.
- The repository does not currently provide an automated SQL Server container or database provisioning script.

## Current limitations

- The frontend is a dashboard shell and requires the backend for authenticated workflows.
- Evidence files must be stored outside the database in private storage with suitable filesystem permissions.
- Production deployment still requires HTTPS, managed secrets, backups, monitoring, rate limiting, and a reviewed evidence-retention policy.
