
# Bank Management System

Spring Boot banking backend with a browser-based dashboard frontend (static UI).

## Overview

- Backend: Spring Boot 3.2 (Java 17), Spring Data JPA, Flyway migrations
- Auth: JWT access tokens + refresh tokens
- DB: PostgreSQL (Flyway applies schema automatically at startup)
- Frontend: Single-file dashboard at `src/main/resources/static/index.html` that talks to `/api/*`

## Prerequisites

- Java 17+ (JDK) installed and `java -version` on PATH
- Maven (optional for builds/run) — see "Troubleshooting" if `mvn` is missing
- PostgreSQL database available (local or remote)

## Environment variables

You can set environment variables (PowerShell examples):

```powershell
$env:DB_HOST = 'localhost'
$env:DB_PORT = '5432'
$env:DB_NAME = 'bankdb'
$env:DB_USER = 'postgres'
$env:DB_PASSWORD = 'password'
$env:JWT_SECRET = 'replace-with-a-secure-value'
```

Or edit `src/main/resources/application.yml` to embed connection values (not recommended for production).

Notes:
- `app.jwt.secret` must be a sufficiently long secret for HMAC signing.
- `DB_PASSWORD` and `JWT_SECRET` are required outside the local profile; no production credentials are embedded in source.
- Flyway migrations in `src/main/resources/db/migration` run automatically on app start.

## Run the backend (development)

Using Maven (recommended if available):

```powershell
# build
mvn clean package

# run the app (dev)
mvn spring-boot:run '-Dspring-boot.run.profiles=local'
```

On this machine, Maven is also available from the local `.tools` folder:

```powershell
.\.tools\apache-maven-3.9.9\bin\mvn.cmd spring-boot:run '-Dspring-boot.run.profiles=local'
```

Or use the helper script:

```powershell
.\run-local.ps1
```

The local profile seeds a development-only administrator: username `admin`, password `Admin@123`.

If Maven is not available you can run the packaged jar (after `mvn clean package` on another machine):

```powershell
java -jar target/*.jar
```

When the app is running, the static dashboard is available at:

- http://localhost:8080/

API docs (OpenAPI / Swagger):

- http://localhost:8080/swagger-ui/index.html

Useful API endpoints:

- `POST /api/auth/register` — register user (json: `username`, `email`, `password`)
- `POST /api/auth/login` — login (json: `username`, `password`) → returns `accessToken` + `refreshToken`
- `POST /api/auth/refresh` — refresh access token (json: `refreshToken`)
- `GET /api/summary` — dashboard summary (requires Bearer token)
- `GET /api/accounts` — list accounts (requires Bearer token)
- `POST /api/deposit`, `/api/withdraw`, `/api/transfer` — operations (form urlencoded)

## Frontend (built-in static dashboard)

This repository includes a simple dashboard served by Spring Boot from `src/main/resources/static/index.html`.

- After starting the backend, open `http://localhost:8080/` in your browser.
- Use the **Auth** panel to register/login. The UI stores `accessToken` and `refreshToken` in `localStorage` and sends the `Authorization: Bearer <token>` header for protected requests.

Optional: serve the static file locally for quick frontend-only testing (no backend integration):

```powershell
# From the repo root (Windows with python available)
python -m http.server 8080 --directory src/main/resources/static
# then open http://localhost:8080/index.html
```

## Database & Migrations

- Flyway migration scripts live in `src/main/resources/db/migration` and apply automatically on app startup.
- If you need to reset the DB for development, drop/recreate the database and let Flyway run on next startup.

## Troubleshooting

- `mvn` not found on Windows: install Maven or use an IDE (IntelliJ/Eclipse) that provides Maven integration. To install via Chocolatey:

```powershell
choco install maven -y
```

- Confirm Java version:

```powershell
java -version
```

- If Flyway fails, inspect logs for DB connection details and ensure env vars are correct.

## Next steps / development

- Add a modern React frontend (the repo currently ships a static dashboard). If you want, I can scaffold a `frontend/` React app and wire it to the backend.
- Add automated tests and a CI workflow to run `mvn test` and build artifacts.

## Quick checklist (copyable)

```powershell
# set env vars
$env:DB_HOST='localhost'; $env:DB_PORT='5432'; $env:DB_NAME='bankdb'; $env:DB_USER='postgres'; $env:DB_PASSWORD='password'; $env:JWT_SECRET='replace-with-a-secure-value'

# run
mvn clean package
mvn spring-boot:run '-Dspring-boot.run.profiles=local'
# then open http://localhost:8080/
```

---

If you want, I can now:

- try running the app here and capture errors (I saw `mvn` was missing earlier), or
- scaffold a React frontend and add API examples/Postman collection.

Pick one and I'll proceed.

