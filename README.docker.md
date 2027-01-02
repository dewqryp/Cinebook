# CineBook local development with Docker

This Compose stack is for local development only. It uses disposable example
credentials and Hibernate `ddl-auto=update`; do not use these settings or
credentials in production.

It expects the repository root to contain `pom.xml`, `backend/`, and
`frontend/`; the backend image builds from the root POM and includes
`backend/src`.

From the repository root in PowerShell:

```powershell
docker compose up --build
```

Open the frontend at <http://localhost:5173>. The backend listens on
<http://localhost:8080>; the Vite `/api` proxy forwards requests to the Compose
backend service. PostgreSQL starts first, and the backend waits until the
database is healthy; Vite waits for the backend healthcheck before starting.

Stop the services with:

```powershell
docker compose down
```

The database volume remains and keeps its data. To delete that volume and all
local database data, run:

```powershell
docker compose down -v
```

The backend container clears the `spring.autoconfigure.exclude` setting from
the application configuration using an empty `SPRING_AUTOCONFIGURE_EXCLUDE`
environment value, then supplies datasource settings for the local PostgreSQL
service. This is external Compose configuration; the application properties
and business code are not changed.
