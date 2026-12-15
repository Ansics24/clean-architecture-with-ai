# orderapp (starter)

Empty starter project of the ordering app for the course. It contains no features yet.

| Part | Folder | Technology |
| --- | --- | --- |
| Backend | `orderapp-backend` | Spring Boot (Java 21, Maven) |
| Frontend | `orderapp-frontend` | Vue 3 with TypeScript (Vite) |
| Database | `docker-compose.yml` | PostgreSQL 17, running locally in Docker |

## Prerequisites

Git, Docker (with Docker Compose), a Java Development Kit version 21 or newer, and Node.js.

## Getting started

1. Start the database:

   ```bash
   docker compose up -d
   ```

2. Start the backend (port 8080):

   ```bash
   cd orderapp-backend
   ./mvnw spring-boot:run
   ```

3. Start the frontend (port 5173) in a second terminal:

   ```bash
   cd orderapp-frontend
   npm install
   npm run dev
   ```

4. Open `http://localhost:5173` in the browser. The start page is empty except for the heading "orderapp".

When the database is reachable, the backend reports the status `UP` at `http://localhost:8080/actuator/health`.

## Database

The database, the user, and the password are all named `orderapp`. The data lives in the Docker volume `orderapp-postgres-data`.

Stop the database:

```bash
docker compose down
```

Delete the database including its data:

```bash
docker compose down -v
```

## Troubleshooting

* **Port already in use:** Stop the program that uses the port, or change the port (database: `docker-compose.yml`, backend: `server.port` in `application.properties`, frontend: `vite.config.ts`).
* **Docker is not running:** Start Docker and run the command again.
* **Backend does not start:** Run `docker compose ps` and check that the database is running and `healthy`.
